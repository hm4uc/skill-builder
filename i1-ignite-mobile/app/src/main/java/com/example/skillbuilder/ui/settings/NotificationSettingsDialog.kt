package com.example.skillbuilder.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationSettingsDialog(
    initialSettings: Map<String, Boolean>,
    onDismiss: () -> Unit,
    onSave: (notifyAtTime: Boolean, notify10MinBefore: Boolean, notify30MinBefore: Boolean) -> Unit
) {
    var notifyAtTime by remember { mutableStateOf(initialSettings["at_time"] ?: true) }
    var notify10MinBefore by remember { mutableStateOf(initialSettings["10_min_before"] ?: false) }
    var notify30MinBefore by remember { mutableStateOf(initialSettings["30_min_before"] ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cài đặt thông báo") },
        text = {
            Column {
                Text("Nhận thông báo lịch học:")
                Spacer(Modifier.height(16.dp))
                CheckboxOption(
                    text = "Tại thời điểm diễn ra",
                    checked = notifyAtTime,
                    onCheckedChange = { notifyAtTime = it }
                )
                CheckboxOption(
                    text = "Trước 10 phút",
                    checked = notify10MinBefore,
                    onCheckedChange = { notify10MinBefore = it }
                )
                CheckboxOption(
                    text = "Trước 30 phút",
                    checked = notify30MinBefore,
                    onCheckedChange = { notify30MinBefore = it }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(notifyAtTime, notify10MinBefore, notify30MinBefore)
                onDismiss()
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun CheckboxOption(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text)
    }
}