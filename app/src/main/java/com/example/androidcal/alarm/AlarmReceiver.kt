package com.example.androidcal.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_EVENT_DESCRIPTION = "extra_event_description"
        const val EXTRA_EVENT_TIME = "extra_event_time"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarm received - broadcast received")

        try {
            val eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0)
            val eventTitle = intent.getStringExtra(EXTRA_EVENT_TITLE) ?: "事项提醒"
            val eventDescription = intent.getStringExtra(EXTRA_EVENT_DESCRIPTION) ?: ""
            val eventTime = intent.getLongExtra(EXTRA_EVENT_TIME, 0)

            Log.d("AlarmReceiver", "Event: $eventTitle, ID: $eventId, Time: $eventTime")

            // 先显示通知
            AlarmNotificationHelper.showAlarmNotification(
                context = context,
                eventId = eventId,
                eventTitle = eventTitle,
                eventDescription = eventDescription,
                eventTime = eventTime
            )

            // 然后启动AlarmActivity
            val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
                putExtra(EXTRA_EVENT_ID, eventId)
                putExtra(EXTRA_EVENT_TITLE, eventTitle)
                putExtra(EXTRA_EVENT_DESCRIPTION, eventDescription)
                putExtra(EXTRA_EVENT_TIME, eventTime)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                }
            }

            try {
                context.startActivity(alarmIntent)
                Log.d("AlarmReceiver", "Started AlarmActivity directly")
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Failed to start AlarmActivity directly: ${e.message}")
                // 如果直接启动失败，尝试通过通知启动
                Log.d("AlarmReceiver", "AlarmActivity start failed, relying on notification")
            }
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Error processing alarm: ${e.message}")
        }
    }
}
