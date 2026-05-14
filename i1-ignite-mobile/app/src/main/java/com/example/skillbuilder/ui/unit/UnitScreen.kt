package com.example.skillbuilder.ui.unit

import android.graphics.Typeface
import android.text.Spanned
import android.text.style.QuoteSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.text.style.UnderlineSpan
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.ui.components.CustomTopAppBar

@Composable
fun HtmlContent(
    html: String,
    modifier: Modifier = Modifier
) {
    if (html.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Không có nội dung học tập",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    // Remove image tags and their content
    val cleanedHtml = html.replace(Regex("<img[^>]*>"), "")

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
    ) {
        ParseHtmlToComposables(cleanedHtml)
    }
}

@Composable
fun ParseHtmlToComposables(html: String) {
    // Split HTML into segments by table tags
    val segments = html.split(Regex("(<table[^>]*>|</table>)"))
    var isTable = false

    segments.forEach { segment ->
        if (segment.startsWith("<table")) {
            isTable = true
            return@forEach
        } else if (segment == "") {
            isTable = false
            return@forEach
        }

        if (isTable) {
            // Render table
            RenderTable(segment)
        } else {
            // Render regular HTML content
            val annotatedString = parseRegularHtmlToAnnotatedString(segment)
            if (annotatedString.isNotBlank()) {
                Text(
                    text = annotatedString,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 24.sp
                    ),
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun RenderTable(html: String) {
    // Regex để tìm tất cả các hàng (tr), bao gồm cả thead và tbody
    val rowRegex = Regex("<tr[^>]*>(.*?)</tr>", RegexOption.DOT_MATCHES_ALL)
    val rows = rowRegex.findAll(html).map { it.groupValues[1] }.toList()

    if (rows.isEmpty()) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(1.dp)
        ) {
            rows.forEachIndexed { index, rowContent ->
                // Regex để tìm tất cả các ô (th hoặc td) trong một hàng
                val cellRegex = Regex("<(th|td)[^>]*>(.*?)</(th|td)>", RegexOption.DOT_MATCHES_ALL)
                val cells = cellRegex.findAll(rowContent).map {
                    val tag = it.groupValues[1] // "th" hoặc "td"
                    val content = it.groupValues[2] // Nội dung bên trong ô
                    tag to content
                }.toList()

                if (cells.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth()) {
                        cells.forEach { (tag, content) ->
                            val isHeader = tag.equals("th", ignoreCase = true)
                            val cellText = extractTextFromTag(content)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isHeader) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .padding(horizontal = 12.dp, vertical = 16.dp)
                            ) {
                                Text(
                                    text = cellText,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isHeader) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    if (index < rows.size - 1) {
                        Divider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

// Loại bỏ các thẻ HTML lồng nhau trong ô
fun extractTextFromTag(html: String): String {
    return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
}

@Composable
fun parseRegularHtmlToAnnotatedString(html: String): AnnotatedString {
    // Process regular HTML content (headings, paragraphs, lists, code, etc.)
    val processedHtml = html
        .replace(Regex("(\n){2,}"), "<br/>")
        .replace("\n", "<br/>")
        .replace("<h1>", "<b><font size='8'>")
        .replace("</h1>", "</font></b><br/>")
        .replace("<h2>", "<b><font size='6'>")
        .replace("</h2>", "</font></b><br/>")
        .replace("<h3>", "<b><font size='4'>")
        .replace("</h3>", "</font></b><br/>")
        .replace("<h4>", "<b><font size='3'>")
        .replace("</h4>", "</font></b><br/>")
        .replace("<h5>", "<b><font size='2'>")
        .replace("</h5>", "</font></b><br/>")
        .replace("<h6>", "<b><font size='1'>")
        .replace("</h6>", "</font></b><br/>")
        .replace("<code>", "<font face='monospace'><bgcolor='#F5F5F5'>")
        .replace("</code>", "</bgcolor></font>")
        .replace("<pre>", "<font face='monospace'><bgcolor='#F5F5F5'>")
        .replace("</pre>", "</bgcolor></font>")
        .replace("<blockquote>", "<quote>")
        .replace("</blockquote>", "</quote>")
        .replace("<ul>", "<br/>")
        .replace("</ul>", "<br/>")
        .replace(Regex("<li>(.*?)</li>")) { matchResult ->
            val content = matchResult.groupValues[1]
            "• $content<br/>"
        }

    // Use HtmlCompat for basic HTML parsing
    val spanned = HtmlCompat.fromHtml(
        processedHtml,
        HtmlCompat.FROM_HTML_MODE_LEGACY
    )

    return spanned.toAnnotatedString()
}

@Composable
fun Spanned.toAnnotatedString(): AnnotatedString {
    return AnnotatedString.Builder().apply {
        val text = this@toAnnotatedString.toString()
        append(text)

        getSpans(0, text.length, Any::class.java).forEach { span ->
            val start = getSpanStart(span)
            val end = getSpanEnd(span)

            when (span) {
                is StyleSpan -> {
                    when (span.style) {
                        Typeface.BOLD -> addStyle(
                            SpanStyle(fontWeight = FontWeight.Bold),
                            start,
                            end
                        )

                        Typeface.ITALIC -> addStyle(
                            SpanStyle(fontStyle = FontStyle.Italic),
                            start,
                            end
                        )

                        Typeface.BOLD_ITALIC -> addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            ),
                            start,
                            end
                        )
                    }
                }

                is UnderlineSpan -> {
                    addStyle(
                        SpanStyle(textDecoration = TextDecoration.Underline),
                        start,
                        end
                    )
                }

                is QuoteSpan -> {
                    addStyle(
                        SpanStyle(
                            background = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        start,
                        end
                    )
                    // Add quote indicator
                    addStyle(
                        SpanStyle(
                            background = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        start,
                        start + 1
                    )
                }

                is TypefaceSpan -> {
                    if (span.family == "monospace") {
                        addStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            start,
                            end
                        )
                    }
                }
            }
        }

        // Add additional styling for headings
        text.lines().forEachIndexed { index, line ->
            if (line.startsWith("• ")) {
                val lineStart = text.indexOf(line)
                addStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    lineStart,
                    lineStart + line.length
                )
            }
        }
    }.toAnnotatedString()
}


@Composable
fun UnitScreen(
    unitId: String,
    unitName: String,
    unitIndex: Int,
    allUnitIds: List<String>,
    allUnitNames: List<String>,
    goalId: String,
    onBack: () -> Unit = {},
    onFlashcardClick: () -> Unit,
    onQAClick: () -> Unit
) {
    val viewModel: UnitViewModel = hiltViewModel()
    val unitContent by viewModel.unitContent.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Load unit content when screen is launched
    LaunchedEffect(unitId) {
        viewModel.loadUnitContent(unitId)
    }

    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = unitName,
                onMenuClick = onBack,
                actions = {
                    // Flashcard button at top right
                    IconButton(
                        onClick = onFlashcardClick,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                CircleShape
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = "To Flashcard",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                menuIcon = Icons.AutoMirrored.Filled.ArrowBack,
            )
        },
        bottomBar = {
            // Q&A button at the end
            Button(
                onClick = onQAClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .height(56.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.QuestionAnswer, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Test", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> {
                    UnitSkeletonLoader()
                }

                !error.isNullOrEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(0.8f),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Lỗi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = error!!,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.loadUnitContent(unitId) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Thử lại")
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        HtmlContent(html = unitContent)
                    }
                }
            }
        }
    }
}


@Composable
fun UnitSkeletonLoader() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.3f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnimation = transition.animateFloat(
        initialValue = -1000f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing,
                delayMillis = 0,
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_animation"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnimation.value - 500, 0f),
        end = Offset(translateAnimation.value + 500f, 0f),
        tileMode = TileMode.Clamp,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Skeleton for multiple text lines with varied widths
        // Title skeleton
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Content skeletons
        repeat(4) {
            // Paragraph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Code block skeleton
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(brush)
        )
    }
}
