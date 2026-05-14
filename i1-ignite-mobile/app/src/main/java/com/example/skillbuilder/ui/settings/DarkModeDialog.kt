package com.example.skillbuilder.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.skillbuilder.R

@Composable
fun DarkModeDialog(
    currentTheme: Int,
    onThemeSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    onRestartApp: () -> Unit // Add this parameter
) {
    var selectedTheme by remember { mutableIntStateOf(currentTheme) }

    // Thêm effect để cập nhật khi currentTheme thay đổi
    LaunchedEffect(currentTheme) {
        selectedTheme = currentTheme
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.width(280.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = stringResource(R.string.select_theme),
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Light mode option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTheme = 0 }
                ) {
                    RadioButton(
                        selected = selectedTheme == 0,
                        onClick = { selectedTheme = 0 }
                    )
                    Text(
                        text = stringResource(R.string.light_mode),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                // Dark mode option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTheme = 1 }
                ) {
                    RadioButton(
                        selected = selectedTheme == 1,
                        onClick = { selectedTheme = 1 }
                    )
                    Text(
                        text = stringResource(R.string.dark_mode),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onThemeSelected(selectedTheme) // Áp dụng theme đã chọn
                        onRestartApp() // Call this after theme selection
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.apply))
                    }
                }
            }
        }
    }
}