package com.example.androidcal.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.androidcal.data.Event

sealed class ScheduleResult {
    object SuccessExact : ScheduleResult()
    object SuccessInexact : ScheduleResult()
    object FailedPastTime : ScheduleResult()
    data class FailedWithError(val message: String) : ScheduleResult()
}

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(event: Event): ScheduleResult {
        val triggerTime = calculateTriggerTime(event)
        val currentTime = System.currentTimeMillis()
        
        Log.d("AlarmScheduler", "Scheduling alarm for event: ${event.title}")
        Log.d("AlarmScheduler", "Current time: $currentTime, Trigger time: $triggerTime")
        
        if (triggerTime <= currentTime) {
            Log.w("AlarmScheduler", "Event time is in the past, skipping alarm scheduling")
            return ScheduleResult.FailedPastTime
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(AlarmReceiver.EXTRA_EVENT_TITLE, event.title)
            putExtra(AlarmReceiver.EXTRA_EVENT_DESCRIPTION, event.description)
            putExtra(AlarmReceiver.EXTRA_EVENT_TIME, event.time)
        }

        val requestCode = (event.id % Int.MAX_VALUE).toInt()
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

        val canScheduleExact = canScheduleExactAlarms()
        
        return if (canScheduleExact) {
            scheduleExactAlarm(triggerTime, pendingIntent, event.title)
        } else {
            Log.w("AlarmScheduler", "Exact alarm permission not granted, using inexact alarm as fallback")
            scheduleInexactAlarm(triggerTime, pendingIntent, event.title)
        }
    }

    private fun scheduleExactAlarm(
        triggerTime: Long,
        pendingIntent: PendingIntent,
        eventTitle: String
    ): ScheduleResult {
        return try {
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
            Log.d("AlarmScheduler", "Scheduled exact alarm for event: $eventTitle at $triggerTime")
            ScheduleResult.SuccessExact
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Security exception when scheduling exact alarm: ${e.message}")
            Log.w("AlarmScheduler", "Falling back to inexact alarm")
            scheduleInexactAlarm(triggerTime, pendingIntent, eventTitle)
        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Error scheduling exact alarm: ${e.message}")
            ScheduleResult.FailedWithError(e.message ?: "Unknown error")
        }
    }

    private fun scheduleInexactAlarm(
        triggerTime: Long,
        pendingIntent: PendingIntent,
        eventTitle: String
    ): ScheduleResult {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
            Log.d("AlarmScheduler", "Scheduled inexact alarm for event: $eventTitle at $triggerTime")
            ScheduleResult.SuccessInexact
        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Error scheduling inexact alarm: ${e.message}")
            ScheduleResult.FailedWithError(e.message ?: "Unknown error")
        }
    }

    fun cancelAlarm(eventId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, eventId)
        }
        val requestCode = (eventId % Int.MAX_VALUE).toInt()
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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
        
        AlarmNotificationHelper.cancelNotification(context, eventId)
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
