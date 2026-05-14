package com.example.skillbuilder.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.skillbuilder.MainActivity
import com.example.skillbuilder.R

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "skillbuilder_channel_id"
        const val NOTIFICATION_ID = "notification_id"
        const val NOTIFICATION_TITLE = "notification_title"
        const val NOTIFICATION_CONTENT = "notification_content"
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Tạo kênh thông báo (cần cho Android 8.0+)
        createNotificationChannel(context)

        // Lấy dữ liệu từ Intent
        val notificationId = intent.getIntExtra(NOTIFICATION_ID, 0)
        val title = intent.getStringExtra(NOTIFICATION_TITLE) ?: "Lịch học sắp tới"
        val content = intent.getStringExtra(NOTIFICATION_CONTENT) ?: "Bạn có một buổi học sắp bắt đầu."

        // Tạo Intent để mở MainActivity khi người dùng nhấn vào thông báo
        val mainActivityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            notificationId, // Dùng notificationId để mỗi pendingIntent là duy nhất
            mainActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Xây dựng thông báo
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_foreground) // icon app
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Tự động xóa thông báo khi người dùng nhấn vào

        // Hiển thị thông báo
        with(NotificationManagerCompat.from(context)) {
            // Kiểm tra quyền trước khi gửi
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Nếu không có quyền, không làm gì cả.
                // Việc xin quyền sẽ được xử lý trong UI.
                return
            }
            notify(notificationId, builder.build())
        }
    }

    private fun createNotificationChannel(context: Context) {
        // Chỉ tạo kênh trên API 26+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Lịch học"
            val descriptionText = "Thông báo về các lịch học sắp tới"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Đăng ký kênh với hệ thống
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}