package com.example.skillbuilder.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

// Một enum để biểu diễn các trạng thái quyền
enum class PermissionStatus {
    Granted,
    Denied,
    PermanentlyDenied, // Bị từ chối vĩnh viễn (chọn "Don't ask again")
    NotApplicable // Cho các phiên bản Android < 13
}

@Composable
fun rememberNotificationPermissionState(
    context: Context,
    onPermissionResult: (Boolean) -> Unit = {}
): Pair<PermissionStatus, () -> Unit> {

    // Chỉ kiểm tra quyền cho Android 13+
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return Pair(PermissionStatus.NotApplicable) {}
    }

    var permissionStatus by remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                PermissionStatus.Granted
            } else {
                PermissionStatus.Denied
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            permissionStatus = if (isGranted) PermissionStatus.Granted else PermissionStatus.Denied
            onPermissionResult(isGranted)
        }
    )

    // Hàm để gọi khi người dùng muốn yêu cầu quyền
    val requestPermission: () -> Unit = {
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    return Pair(permissionStatus, requestPermission)
}

// Hàm tiện ích để mở cài đặt ứng dụng
fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    context.startActivity(intent)
}