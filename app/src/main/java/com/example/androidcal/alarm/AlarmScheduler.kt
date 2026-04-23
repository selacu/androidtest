package com.example.androidcal.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.androidcal.data.Event

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(event: Event) {
        val triggerTime = calculateTriggerTime(event)
        
        if (triggerTime <= System.currentTimeMillis()) {
            Log.w("AlarmScheduler", "Event time is in the past, skipping alarm scheduling")
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(AlarmReceiver.EXTRA_EVENT_TITLE, event.title)
            putExtra(AlarmReceiver.EXTRA_EVENT_DESCRIPTION, event.description)
            putExtra(AlarmReceiver.EXTRA_EVENT_TIME, event.time)
        }

        val requestCode = event.id.toInt()
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
            Log.d("AlarmScheduler", "Scheduled alarm for event: ${event.title} at $triggerTime")
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Security exception when scheduling alarm: ${e.message}")
        }
    }

    fun cancelAlarm(eventId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val requestCode = eventId.toInt()
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags
        )

        alarmManager.cancel(pendingIntent)
        Log.d("AlarmScheduler", "Cancelled alarm for eventId: $eventId")
    }

    private fun calculateTriggerTime(event: Event): Long {
        return event.time
    }

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }
}
