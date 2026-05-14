package com.example.skillbuilder.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.model.LearningPlan
import java.time.LocalDateTime
import java.time.ZoneId

class NotificationScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val userPreferences = UserPreferences(context)

    @RequiresApi(Build.VERSION_CODES.O)
    fun scheduleNotificationsForPlan(plan: LearningPlan) {
        val settings = userPreferences.getNotificationPreferences()

        // Hủy các thông báo cũ của unit này trước khi đặt lịch mới để tránh trùng lặp
        cancelNotificationsForPlan(plan)

        // Lên lịch dựa trên cài đặt của người dùng
        if (settings["at_time"] == true) {
            schedule(plan, 0)
        }
        if (settings["10_min_before"] == true) {
            schedule(plan, 10)
        }
        if (settings["30_min_before"] == true) {
            schedule(plan, 30)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun schedule(plan: LearningPlan, minutesBefore: Long) {
        val notificationTime = plan.startDateTime.minusMinutes(minutesBefore)

        // Chỉ lên lịch nếu thời gian trong tương lai
        if (notificationTime.isAfter(LocalDateTime.now())) {
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra(NotificationReceiver.NOTIFICATION_ID, createNotificationId(plan.unitId, minutesBefore))
                putExtra(NotificationReceiver.NOTIFICATION_TITLE, plan.courseName)
                putExtra(NotificationReceiver.NOTIFICATION_CONTENT, "Buổi học '${plan.unitName}' sắp bắt đầu.")
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                createNotificationId(plan.unitId, minutesBefore), // Request code phải là duy nhất
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Kiểm tra quyền trước khi đặt lịch
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        notificationTime.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    notificationTime.atZone(ZoneId.systemDefault()).toEpochSecond() * 1000,
                    pendingIntent
                )
            }
        }
    }

    fun cancelNotificationsForPlan(plan: LearningPlan) {
        // Hủy tất cả các pending intent có thể có cho unit này
        cancelAlarm(createNotificationId(plan.unitId, 0))
        cancelAlarm(createNotificationId(plan.unitId, 10))
        cancelAlarm(createNotificationId(plan.unitId, 30))
    }

    private fun cancelAlarm(requestCode: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Tạo một ID duy nhất cho mỗi thông báo dựa trên unitId và thời gian báo trước.
     * Điều này rất quan trọng để có thể đặt và hủy đúng báo thức.
     */
    private fun createNotificationId(unitId: String, minutesBefore: Long): Int {
        // Tạo một ID số nguyên từ hash code của chuỗi và cộng thêm offset
        return (unitId.hashCode() + minutesBefore).toInt()
    }

    /**
        * Gửi một thông báo thử nghiệm.
        * @param delayInSeconds Thời gian trì hoãn trước khi gửi, tính bằng giây.
     */
    fun scheduleTestNotification(delayInSeconds: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.NOTIFICATION_ID, 9999) // Dùng một ID riêng cho test
            putExtra(NotificationReceiver.NOTIFICATION_TITLE, "Thông báo thử nghiệm")
            putExtra(NotificationReceiver.NOTIFICATION_CONTENT, "Nếu bạn thấy thông báo này, chức năng đang hoạt động tốt!")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            9999, // Request code riêng cho test
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = System.currentTimeMillis() + delayInSeconds * 1000

        // Kiểm tra quyền trước khi đặt lịch
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }
}