package com.example.skillbuilder.ui.onboarding

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.data.remote.dto.Goal
import com.example.skillbuilder.ui.components.CustomTopAppBar

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalInitiationScreen(
    onBackClick: () -> Unit = { },
    onGoalCreated: (Goal, Boolean) -> Unit = { _, _ -> }, // Callback now passes the full Goal
    viewModel: GoalInitiationViewModel = hiltViewModel()
) {
    val focusManager = LocalFocusManager.current
    val goal = remember { mutableStateOf("") }
    val selectedLevel = remember { mutableStateOf<String?>(null) }
    val detailDescription = remember { mutableStateOf("") }

    val levels = listOf("beginner", "intermediate", "advanced")
    var estimatedHours by remember { mutableFloatStateOf(20f) }
    val expandedLevel = remember { mutableStateOf(false) }
    var showOptions by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()
    val errorMsg by viewModel.errorMsg.collectAsState()
//    val createdGoal by viewModel.createdGoal.collectAsState()


    // Handle navigation on goal created
//    LaunchedEffect(createdGoal) {
//        if (createdGoal != null) {
//            onGoalCreated(createdGoal!!, true) // Navigate with the created goal
//            viewModel.clearCreatedGoal()
//        }
//    }
    // Lắng nghe sự kiện một lần từ SharedFlow
    LaunchedEffect(Unit) {
        viewModel.goalCreationEvent.collect { createdGoal ->
            // Khi nhận được sự kiện, thực hiện điều hướng
            onGoalCreated(createdGoal, true)
        }
    }

    LaunchedEffect(isLoading) {
        if (isLoading) {
            focusManager.clearFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // Dismiss keyboard when clicking outside text fields
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }) {
        Scaffold(
            topBar = {
                CustomTopAppBar(
                    title = "Khởi tạo mục tiêu học tập",
                    onMenuClick = { onBackClick() },
                    menuIcon = Icons.AutoMirrored.Filled.ArrowBack
                )
            },
            content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        ),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .padding(8.dp),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Required: Target Name
                            Column {
                                Text(
                                    "Tên mục tiêu",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                OutlinedTextField(
                                    value = goal.value,
                                    onValueChange = {
                                        if (it.length <= 30) goal.value = it
                                    },
                                    label = { Text("Bạn muốn học gì?") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "Goal",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    placeholder = { Text("Ví dụ: Lập trình android") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    maxLines = 1,
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    colors = outlinedTextFieldColors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )
                                Text(
                                    text = "${goal.value.length}/30 ký tự",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }

                            // Required: Estimate hours per week
                            Column {
                                Text(
                                    "Thời gian dự kiến hoàn thành",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Minus button
                                    IconButton(
                                        onClick = {
                                            if (estimatedHours > 1f) estimatedHours =
                                                estimatedHours - 1f
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Decrease hours",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    // Hours display and slider
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${estimatedHours.toInt()} giờ",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Slider(
                                            value = estimatedHours,
                                            onValueChange = { estimatedHours = it },
                                            valueRange = 4f..56f,
                                            steps = 51,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    // Plus button
                                    IconButton(
                                        onClick = {
                                            if (estimatedHours < 168f) estimatedHours =
                                                estimatedHours + 1f
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Increase hours",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            // Optional fields section
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showOptions = !showOptions }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (showOptions) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                            contentDescription = "Additional options",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (showOptions) "Ẩn lựa chọn" else "Thêm lựa chọn",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = showOptions,
                                        enter = expandVertically(),
                                        exit = shrinkVertically()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            // Optional: Level
                                            Column {
                                                Text(
                                                    "Trình độ hiện tại",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.8f
                                                    ),
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                                OutlinedButton(
                                                    onClick = { expandedLevel.value = true },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp)),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Dns,
                                                        contentDescription = "Level",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        selectedLevel.value ?: "Chọn trình độ",
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = expandedLevel.value,
                                                    onDismissRequest = {
                                                        expandedLevel.value = false
                                                    }
                                                ) {
                                                    levels.forEach { level ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    level,
                                                                    style = MaterialTheme.typography.bodyMedium
                                                                )
                                                            },
                                                            onClick = {
                                                                selectedLevel.value = level
                                                                expandedLevel.value = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            // Optional: Detail Description
                                            Column {
                                                Text(
                                                    "Mô tả chi tiết",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.8f
                                                    ),
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                                OutlinedTextField(
                                                    value = detailDescription.value,
                                                    onValueChange = {
                                                        if (it.length <= 200) detailDescription.value =
                                                            it
                                                    },
                                                    label = { Text("Bạn muốn đạt được điều gì?") },
                                                    placeholder = { Text("Mô tả mục tiêu của bạn...") },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp),
                                                    maxLines = 5,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = outlinedTextFieldColors(
                                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                                    )
                                                )
                                                Text(
                                                    text = "${detailDescription.value.length}/200 ký tự",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.6f
                                                    ),
                                                    modifier = Modifier.align(Alignment.End)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (errorMsg != null) {
                                Text(
                                    text = errorMsg ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                                        .padding(12.dp)
                                )
                            }

                            // Submit Button
                            Button(
                                onClick = {
                                    viewModel.generateLearningPlan(
                                        title = goal.value,
                                        level = selectedLevel.value,
                                        estimateHours = estimatedHours.toInt(),
                                        description = detailDescription.value
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                enabled = goal.value.isNotBlank() && !isLoading,
                                shape = RoundedCornerShape(32.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                if (isLoading) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 3.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            "Đang tạo lộ trình...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                } else {
                                    Text(
                                        "Tạo lộ trình",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
        // Thêm lớp phủ loading
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = false) {}, // Chặn tất cả tương tác
            )
        }
    }
}
