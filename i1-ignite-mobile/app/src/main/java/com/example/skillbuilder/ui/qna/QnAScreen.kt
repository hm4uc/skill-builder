package com.example.skillbuilder.ui.qna

import android.annotation.SuppressLint
import android.media.MediaPlayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.R
import com.example.skillbuilder.ui.components.CustomTopAppBar
import com.example.skillbuilder.ui.components.QACard

@SuppressLint("MutableCollectionMutableState")
@Composable
fun QnAScreen(
    unitId: String,
    unitName: String,
    unitIndex: Int,
    allUnitIds: List<String>,
    allUnitNames: List<String>,
    goalId: String,
    onBackClick: () -> Unit,
    onNextUnit: (nextUnitId: String, nextUnitName: String) -> Unit,
    viewModel: QnAViewModel = hiltViewModel()
) {
    val questions by viewModel.questions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    val errorMessage by viewModel.errorMessage.collectAsState()
    val submissionResult by viewModel.submissionResult.collectAsState()
    val answerDetails by viewModel.answerDetails.collectAsState()
    val showSkeleton by viewModel.showSkeleton.collectAsState()

    val correctAnswers = questions.count { question ->
        selectedAnswers[question.id] == question.correctAnswerIndex
    }

    // Only show results after submission is complete (not during loading)
    val showResults = submitted && !isLoading && submissionResult != null

    var showResultDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Calculate next unit information using actual names
    val nextUnitIndex = unitIndex + 1
    val hasNextUnit = nextUnitIndex < allUnitIds.size
    val nextUnitId = if (hasNextUnit) allUnitIds[nextUnitIndex] else ""
    val nextUnitName = if (hasNextUnit) allUnitNames[nextUnitIndex] else ""

    // Load questions only on first entry or when unitId changes
    LaunchedEffect(unitId) {
        viewModel.fetchQuestions(unitId)
    }

    val canProceed =
        showResults && (questions.isNotEmpty() && correctAnswers >= (questions.size * 0.7))

    // Add this LaunchedEffect to show dialog when results are available
    LaunchedEffect(showResults) {
        if (showResults) {
            showResultDialog = true
            // Play sound based on result
            val soundResource = if (canProceed) {
                R.raw.pass
            } else {
                R.raw.fail
            }
            MediaPlayer.create(context, soundResource).start()
        }
    }

    LaunchedEffect(submissionResult) {
        submissionResult?.let {
            isSubmitting = false
            submitted = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Scaffold(
            topBar = {
                CustomTopAppBar(
                    title = "Q&A: $unitName",
                    onMenuClick = onBackClick,
                    menuIcon = Icons.AutoMirrored.Filled.ArrowBack,
                    menuContentDescription = "Back"
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                if (isLoading && showSkeleton) {
                    // Hiển thị skeleton khi đang tải
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(5) {
                            QACardSkeleton()
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                } else {
                    errorMessage?.let {
                        Text(text = it, color = Color.Red, modifier = Modifier.padding(8.dp))
                    }

                    // Kiểm tra null trước khi hiển thị câu hỏi
                    if (questions.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Không có câu hỏi nào")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(questions) { index, question ->
                                // Tìm kết quả chi tiết cho câu hỏi này (nếu đã nộp bài)
                                val detail = if (showResults) {
                                    answerDetails.find { it.questionId == question.id.toInt() }
                                } else {
                                    null
                                }

                                // Xác định xem câu trả lời có đúng không
                                val isCorrect = detail?.let {
                                    selectedAnswers[question.id] == question.correctAnswerIndex
                                } == true

                                QACard(
                                    index = index,
                                    question = question,
                                    selectedAnswerIndex = selectedAnswers[question.id],
                                    onAnswerSelected = { answerIndex ->
                                        if (!submitted && !isSubmitting) { // Prevent selection during submission
                                            selectedAnswers[question.id] = answerIndex
                                        }
                                    },
                                    showExplanation = showResults, // Only show explanation after results
                                    isCorrect = isCorrect,
                                    enabled = !submitted && !isSubmitting, // Disable selection after submission
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            // --- Item cuối cùng ---
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (showResults) {
                                        Text(
                                            text = "Kết quả: ${submissionResult!!.results.correct}/${submissionResult!!.results.total}",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = "Điểm số: ${submissionResult!!.results.score}%",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    if (!submitted) {
                                        Button(
                                            onClick = {
                                                isSubmitting = true
                                                viewModel.submitAnswers(unitId, selectedAnswers)
                                            },
                                            enabled = selectedAnswers.size == questions.size && !isSubmitting,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp)
                                                .height(48.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                            )
                                        ) {
                                            if (isSubmitting) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(24.dp),
                                                        strokeWidth = 3.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(
                                                        "Đang chấm điểm...",
                                                        style = MaterialTheme.typography.titleMedium,
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    "Nộp bài",
                                                    style = MaterialTheme.typography.titleMedium,
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp),
                                            horizontalArrangement = if (canProceed) Arrangement.SpaceBetween else Arrangement.Center
                                        ) {
                                            Button(
                                                onClick = {
                                                    selectedAnswers.clear()
                                                    submitted = false
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.secondary
                                                )
                                            ) {
                                                Text(
                                                    "Làm lại",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSecondary
                                                )
                                            }

                                            if (canProceed) {
                                                Spacer(Modifier.width(16.dp))
                                                Button(
                                                    onClick = {
                                                        if (hasNextUnit) {
                                                            onNextUnit(nextUnitId, nextUnitName)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = MaterialTheme.colorScheme.primary
                                                    )
                                                ) {
                                                    Text(
                                                        "Unit kế tiếp",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reset submitting state when results arrive
        LaunchedEffect(submissionResult) {
            if (submissionResult != null) {
                isSubmitting = false
            }
        }

        // Handle errors during submission
        LaunchedEffect(errorMessage) {
            if (errorMessage != null && isSubmitting) {
                isSubmitting = false
                submitted = false
            }
        }

        if (showResultDialog) {
            AlertDialog(
                onDismissRequest = { showResultDialog = false },
                icon = {
                    Icon(
                        imageVector = if (canProceed) Icons.Default.CheckCircle else Icons.Default.MoodBad,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = if (canProceed) Color.Green else Color.Red
                    )
                },
                title = {
                    Text(if (canProceed) "Chúc mừng!" else "Rất tiếc!")
                },
                text = {
                    Text(
                        if (canProceed)
                            "Bạn đã vượt qua unit này với ${correctAnswers}/${questions.size} câu đúng!"
                        else "Bạn chưa vượt qua unit này. Cần ít nhất ${(questions.size * 0.7).toInt()} câu đúng.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showResultDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("OK", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }

        if (isSubmitting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = false) {}, // Chặn tất cả tương tác
            )
        }
    }
}