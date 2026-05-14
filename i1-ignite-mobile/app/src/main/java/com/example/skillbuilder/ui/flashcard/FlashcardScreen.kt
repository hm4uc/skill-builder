package com.example.skillbuilder.ui.flashcard

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.R
import com.example.skillbuilder.data.remote.dto.Flashcard
import com.example.skillbuilder.ui.components.CustomTopAppBar
import kotlinx.coroutines.delay

@Composable
fun FlashcardScreen(
    unitId: String,
    unitName: String,
    onBackClick: () -> Unit = {}
) {
    val viewModel: FlashcardViewModel = hiltViewModel()
    val flashcards = viewModel.flashcards
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val currentIndex = viewModel.currentIndex
    val successMessage = viewModel.successMessage
    var isFlipped by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Flashcard?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val pendingDelete = viewModel.pendingDeleteFlashcard

    // Add effect to track generation state
    LaunchedEffect(viewModel.isGenerating) {
        if (viewModel.isGenerating) {
            // Show loading during generation
        }
    }

    // Load flashcards khi màn hình được tạo
    LaunchedEffect(unitId) {
        viewModel.loadFlashcards(unitId)
    }

    // Hiển thị thông báo thành công
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Short
            )
            viewModel.setSuccessMessage(null) // Reset sau khi hiển thị
        }
    }

    // Hiển thị thông báo lỗi
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Short
            )
            viewModel.setErrorMessage(null) // Reset error after showing
        }
    }

    Scaffold(
        topBar = {
            CustomTopAppBar(
                title = "Flashcards: $unitName",
                onMenuClick = onBackClick,
                menuIcon = Icons.AutoMirrored.Filled.ArrowBack,
                menuContentDescription = "Back",
                actions = {
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                CircleShape
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Flashcard",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        content = { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            ) {
                if (isLoading && flashcards.isEmpty()) {
                    FlashcardSkeletonLoader()
                } else if (flashcards.isEmpty()) {
                    EmptyFlashcardsState(
                        onAdd = { showCreateDialog = true },
                        onGenerate = { viewModel.generateFlashcards() },
                        isGenerating = viewModel.isGenerating
                    )
                } else {
                    FlashcardContent(
                        flashcards = flashcards,
                        currentIndex = currentIndex,
                        isFlipped = isFlipped,
                        onFlip = { isFlipped = !isFlipped },
                        onSwipe = { direction ->
                            val newIndex =
                                (currentIndex + direction).coerceIn(0, flashcards.size - 1)
                            if (newIndex != currentIndex) {
                                viewModel.updateCurrentIndex(newIndex)
                                isFlipped = false // Reset flip state on swipe
                            }
                        },
                        onEdit = { showEditDialog = it },
                        onDelete = { card ->
                            viewModel.setPendingDelete(card)
                        },
                        onAdd = { showCreateDialog = true },
                        onShuffle = {
                            viewModel.shuffleFlashcards()
                            isFlipped = false
                        }
                    )
                }

                if (showCreateDialog) {
                    FlashcardDialog(
                        onDismiss = { showCreateDialog = false },
                        onConfirm = { front, back ->
                            viewModel.createFlashcard(front, back)
                            showCreateDialog = false
                        }
                    )
                }

                showEditDialog?.let { card ->
                    FlashcardDialog(
                        initial = card,
                        onDismiss = { showEditDialog = null },
                        onConfirm = { front, back ->
                            viewModel.updateFlashcard(card.id, front, back)
                            showEditDialog = null
                        }
                    )
                }

                if (isLoading && flashcards.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
                            .pointerInput(Unit) { } // Chặn tất cả tương tác
                            .clickable(enabled = false) {}, // Chặn thêm tương tác
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                // Thêm Dialog xác nhận xóa
                if (pendingDelete != null) {
                    AlertDialog(
                        onDismissRequest = { viewModel.setPendingDelete(null) },
                        title = { Text("Xác nhận xóa") },
                        text = { Text("Bạn có chắc chắn muốn xóa thẻ này không?") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.setPendingDelete(null)
                                    viewModel.deleteFlashcard(pendingDelete.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                enabled = !isLoading
                            ) {
                                Text("Xóa")
                            }
                        },
                        dismissButton = {
                            OutlinedButton(
                                onClick = { viewModel.setPendingDelete(null) },
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary
                                ),
                                enabled = !isLoading
                            ) {
                                Text("Hủy")
                            }
                        }
                    )
                }
            }
        }
    )
}


@Composable
fun EmptyFlashcardsState(
    onAdd: () -> Unit,
    onGenerate: () -> Unit,
    isGenerating: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "No flashcards yet!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isGenerating) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Generating flashcards...")
        } else {
            Button(
                onClick = onGenerate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Generate Flashcards with AI")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("or", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Manual Flashcard")
            }
        }
    }
}


@OptIn(ExperimentalAnimationApi::class)
@Composable
fun FlashcardContent(
    flashcards: List<Flashcard>,
    currentIndex: Int,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onSwipe: (Int) -> Unit,
    onEdit: (Flashcard) -> Unit,
    onDelete: (Flashcard) -> Unit,
    onAdd: () -> Unit,
    onShuffle: () -> Unit
) {
    if (flashcards.isEmpty()) return

    val card = flashcards[currentIndex]
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "flip"
    )

    // Progress indicator
    val progress = (currentIndex + 1).toFloat() / flashcards.size.toFloat()

    var isAutoPlay by remember { mutableStateOf(false) }
    var autoPlayStep by remember { mutableIntStateOf(0) } // 0 = front, 1 = back


    // Thêm MediaPlayer cho âm thanh lật thẻ
    val context = LocalContext.current
    val flipSound = remember { MediaPlayer.create(context, R.raw.flip) }

    // Hàm lật thẻ, chuyển thẻ với âm thanh
    val flipWithSound: () -> Unit = {
        onFlip()
        try {
            if (flipSound.isPlaying) {
                flipSound.seekTo(0)
            }
            flipSound.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    val onSwipeWithSound: (Int) -> Unit = { direction ->
        try {
            if (flipSound.isPlaying) {
                flipSound.seekTo(0)
            }
            flipSound.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        onSwipe(direction)
    }

    // Track swipe direction for animations
    var swipeDirection by remember { mutableIntStateOf(1) }

    // Auto play timer logic
    LaunchedEffect(isAutoPlay, currentIndex, isFlipped, autoPlayStep) {
        if (isAutoPlay) {
            // Dừng auto play nếu đang ở thẻ cuối cùng và đã lật mặt sau
            if (currentIndex >= flashcards.lastIndex && isFlipped) {
                isAutoPlay = false
                return@LaunchedEffect
            }

            delay(3000)

            if (autoPlayStep == 0 && !isFlipped) {
                // Show back after 3s on front
                flipWithSound()
                autoPlayStep = 1
            } else if (autoPlayStep == 1 && isFlipped) {
                // Show next card after 3s on back
                flipWithSound() // Flip back to front first
                if (currentIndex < flashcards.lastIndex) {
                    swipeDirection = 1
                    onSwipe(1) // Move to next card without sound
                    autoPlayStep = 0 // Reset to front for next card
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress bar and card count
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(
                            durationMillis = 1000,
                            easing = FastOutSlowInEasing
                        ),
                        label = "flashcardProgressAnimation"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset(500f, 0f)
                                )
                            )
                            .clip(RoundedCornerShape(5.dp))
                    )
                }

                Text(
                    "${currentIndex + 1} of ${flashcards.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }

            // Flashcard with slide animation
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1

                    // Slide in/out animation with fade
                    (fadeIn(animationSpec = tween(300)) +
                            slideInHorizontally(animationSpec = tween(300)) { fullWidth -> fullWidth * direction } with
                            fadeOut(animationSpec = tween(300)) +
                            slideOutHorizontally(animationSpec = tween(300)) { fullWidth -> -fullWidth * direction })
                },
                label = "cardTransition"
            ) { targetIndex ->
                val targetCard = flashcards[targetIndex]
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    // Play flip sound
                                    try {
                                        if (flipSound.isPlaying) flipSound.seekTo(0)
                                        flipSound.start()
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                    onFlip()
                                }
                            )
                        }
                ) {
                    // Front of card
                    if (rotation < 90f) {
                        CardFront(content = targetCard.front ?: "")
                    } else {
                        // Back of card (rotated 180 degrees)
                        CardBack(content = targetCard.back ?: "")
                    }
                }
            }


            // Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            swipeDirection = -1
                            onSwipeWithSound(-1)
                        },
                        enabled = currentIndex > 0,
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous",
                            tint = if (currentIndex > 0) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }

                    // Flip button
                    FilledTonalButton(
                        onClick = {
                            try {
                                if (flipSound.isPlaying) flipSound.seekTo(0)
                                flipSound.start()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            onFlip()
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .height(48.dp)
                    ) {
                        Text(
                            if (isFlipped) "Show Question" else "Show Answer",
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(
                        onClick = {
                            swipeDirection = 1
                            onSwipeWithSound(1)
                        },
                        enabled = currentIndex < flashcards.lastIndex,
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next",
                            tint = if (currentIndex < flashcards.lastIndex) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Auto-play toggle
                    IconButton(
                        onClick = {
                            isAutoPlay = !isAutoPlay
                            autoPlayStep = if (isFlipped) 1 else 0
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                if (isAutoPlay) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            if (isAutoPlay) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isAutoPlay) "Pause" else "Auto Play",
                            tint = if (isAutoPlay) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Shuffle button
                    IconButton(
                        onClick = onShuffle,
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Shuffle,
                            contentDescription = "Shuffle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Edit button
                    IconButton(
                        onClick = { onEdit(card) },
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Delete button
                    IconButton(
                        onClick = { onDelete(card) },
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    // Clean up MediaPlayer
    DisposableEffect(Unit) {
        onDispose {
            flipSound.release()
        }
    }
}


@Composable
fun CardFront(content: String) {
    Card(
        modifier = Modifier.fillMaxSize(),
        elevation = CardDefaults.cardElevation(8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        )
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Question",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = content,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun CardBack(content: String) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f },
        elevation = CardDefaults.cardElevation(8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                        )
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Answer",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = content,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}


@Composable
fun FlashcardDialog(
    initial: Flashcard? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val maxChars = 300
    var front by remember { mutableStateOf(initial?.front ?: "") }
    var back by remember { mutableStateOf(initial?.back ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "New Flashcard" else "Edit Flashcard",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = front,
                    onValueChange = {
                        front = if (it.length <= maxChars) it else it.take(maxChars)
                    },
                    label = { Text("Front") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 6,
                    supportingText = {
                        Text("${front.length} / $maxChars")
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = back,
                    onValueChange = {
                        back = if (it.length <= maxChars) it else it.take(maxChars)
                    },
                    label = { Text("Back") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 6,
                    supportingText = {
                        Text("${back.length} / $maxChars")
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(front, back)
                    onDismiss()
                },
                enabled = front.isNotBlank() && back.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Lưu", fontWeight = FontWeight.Medium)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Hủy", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp)

    )
}


@Composable
fun FlashcardSkeletonLoader() {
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
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Skeleton for progress bar and card count
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress bar skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(brush)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card count skeleton
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
        }

        // Skeleton for flashcard card
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )

        // Skeleton for controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Navigation buttons skeleton
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(brush)
                )

                // Flip button
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brush)
                )

                // Next button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(brush)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons skeleton
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(brush)
                    )
                }
            }
        }
    }
}