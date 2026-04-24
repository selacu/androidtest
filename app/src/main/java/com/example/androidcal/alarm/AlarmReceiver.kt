package com.example.androidcal.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_EVENT_DESCRIPTION = "extra_event_description"
        const val EXTRA_EVENT_TIME = "extra_event_time"
        private const val WAKELOCK_TAG = "AndroidCal:AlarmWakeLock"
        private const val WAKELOCK_TIMEOUT = 60 * 1000L // 60秒
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarm received - broadcast received")

        // 获取 WakeLock 确保设备保持唤醒状态
        val wakeLock = acquireWakeLock(context)
        
        try {
            val eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0)
            val eventTitle = intent.getStringExtra(EXTRA_EVENT_TITLE) ?: "事项提醒"
            val eventDescription = intent.getStringExtra(EXTRA_EVENT_DESCRIPTION) ?: ""
            val eventTime = intent.getLongExtra(EXTRA_EVENT_TIME, 0)

            Log.d("AlarmReceiver", "Event: $eventTitle, ID: $eventId, Time: $eventTime")

            // 先显示通知（带全屏 Intent）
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
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                }
            }

            try {
                context.startActivity(alarmIntent)
                Log.d("AlarmReceiver", "Started AlarmActivity directly")
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Failed to start AlarmActivity directly: ${e.message}")
                Log.d("AlarmReceiver", "AlarmActivity start failed, relying on full-screen intent from notification")
            }
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Error processing alarm: ${e.message}")
        } finally {
            // 释放 WakeLock（AlarmActivity 会获取自己的 WakeLock）
            releaseWakeLock(wakeLock)
        }
    }

    private fun acquireWakeLock(context: Context): PowerManager.WakeLock? {
        return try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or
                        PowerManager.ACQUIRE_CAUSES_WAKEUP,
                WAKELOCK_TAG
            )
            wakeLock.acquire(WAKELOCK_TIMEOUT)
            Log.d("AlarmReceiver", "WakeLock acquired")
            wakeLock
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Failed to acquire WakeLock: ${e.message}")
            null
        }
    }

    private fun releaseWakeLock(wakeLock: PowerManager.WakeLock?) {
        try {
            wakeLock?.let {
                if (it.isHeld) {
                    it.release()
                    Log.d("AlarmReceiver", "WakeLock released")
                }
            }
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Failed to release WakeLock: ${e.message}")
        }
    }
}
