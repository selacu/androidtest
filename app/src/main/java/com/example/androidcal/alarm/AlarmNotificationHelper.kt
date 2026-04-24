package com.example.androidcal.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.androidcal.MainActivity
import com.example.androidcal.R

object AlarmNotificationHelper {

    const val CHANNEL_ID = "alarm_channel"
    const val CHANNEL_NAME = "闹钟提醒"
    const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "事项闹钟提醒通知"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showAlarmNotification(
        context: Context,
        eventId: Long,
        eventTitle: String,
        eventDescription: String,
        eventTime: Long
    ) {
        Log.d("AlarmNotificationHelper", "Showing alarm notification for event: $eventTitle")
        createNotificationChannel(context)

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, eventId)
            putExtra(AlarmReceiver.EXTRA_EVENT_TITLE, eventTitle)
            putExtra(AlarmReceiver.EXTRA_EVENT_DESCRIPTION, eventDescription)
            putExtra(AlarmReceiver.EXTRA_EVENT_TIME, eventTime)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            eventId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(eventTitle)
            .setContentText(eventDescription.ifEmpty { "点击查看详情" })
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setOngoing(false)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(NOTIFICATION_ID + eventId.toInt(), notificationBuilder.build())
                Log.d("AlarmNotificationHelper", "Notification shown successfully for event: $eventTitle")
            } catch (e: SecurityException) {
                Log.e("AlarmNotificationHelper", "Security exception when showing notification: ${e.message}")
                e.printStackTrace()
            } catch (e: Exception) {
                Log.e("AlarmNotificationHelper", "Error showing notification: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun cancelNotification(context: Context, eventId: Long) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID + eventId.toInt())
    }
}
