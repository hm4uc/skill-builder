package com.example.skillbuilder.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun CustomTopAppBar(
    title: String,
    onMenuClick: () -> Unit,
    menuIcon: ImageVector = Icons.Default.Menu,
    menuContentDescription: String = "Menu",
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    // State để lưu thời gian click cuối
    var lastClickTime by remember { mutableLongStateOf(0L) }

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        tonalElevation = 4.dp, // Tùy chỉnh bóng đổ nếu cần
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .statusBarsPadding(), // Add status bar padding
            contentAlignment = Alignment.BottomStart // Align content to bottom
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 16.dp) // Padding bottom only
            ) {

                /* Click lần 1: Drawer bắt đầu mở
                   Click lần 2: Drawer chưa mở xong đã bắt đầu một animation khác
                   Compose không biết phải render drawer ở trạng thái nào: Màn hình trắng */

                IconButton(
                    // fix debounce click
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastClickTime > 500) { // Debounce 500ms
                            lastClickTime = currentTime
                            onMenuClick()
                        }
                    }
                ) {
                    Icon(
                        imageVector = menuIcon,
                        contentDescription = menuContentDescription,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .weight(1f) //
                )

                if (actions != null) {
                    actions()
                }
            }
        }

    }
}
