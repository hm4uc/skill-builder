package com.example.skillbuilder.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.skillbuilder.data.remote.dto.Question

@Composable
fun QACard(
    index: Int,
    question: Question,
    selectedAnswerIndex: Int?,
    onAnswerSelected: (Int) -> Unit,
    showExplanation: Boolean,
    isCorrect: Boolean,
    enabled: Boolean = true
) {
    var isExplanationVisible by remember { mutableStateOf(false) }

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Câu ${index + 1}: ${question.content}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            question.options.forEachIndexed { optIndex, option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = !showExplanation,
                            onClick = { onAnswerSelected(optIndex) }
                        )
                        .padding(vertical = 6.dp)
                ) {
                    RadioButton(
                        selected = selectedAnswerIndex == optIndex,
                        onClick = { if (enabled) onAnswerSelected(optIndex) },
                        enabled = enabled,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = when {
                                showExplanation && selectedAnswerIndex == optIndex -> {
                                    if (isCorrect) Color.Green
                                    else Color.Red
                                }
                                else -> MaterialTheme.colorScheme.primary
                            },
                            unselectedColor = if (showExplanation && selectedAnswerIndex == optIndex && !isCorrect) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    )
                    Text(
                        option,
                        modifier = Modifier.weight(1f),
                        color = if (showExplanation && selectedAnswerIndex == optIndex) {
                            if (isCorrect) Color.Green.copy(green = 0.8f)
                            else Color.Red
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            if (showExplanation) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = { isExplanationVisible = !isExplanationVisible },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                ) {
                    Text(if (isExplanationVisible) "Ẩn giải thích" else "Hiển thị giải thích")
                }

                if (isExplanationVisible) {
                    Text(
                        text = "👉 ${question.explanation}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}