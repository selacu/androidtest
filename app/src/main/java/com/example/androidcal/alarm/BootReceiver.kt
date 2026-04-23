package com.example.androidcal.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.androidcal.data.AppDatabase
import com.example.androidcal.data.EventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device boot completed, rescheduling alarms")

            val database = AppDatabase.getDatabase(context)
            val repository = EventRepository(database.eventDao())
            val alarmScheduler = AlarmScheduler(context)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val events = repository.getAllEvents().first()
                    val currentTime = System.currentTimeMillis()
                    
                    events.forEach { event ->
                        if (event.time > currentTime) {
                            alarmScheduler.scheduleAlarm(event)
                            Log.d("BootReceiver", "Rescheduled alarm for event: ${event.title}")
                        }
                    }
                    
                    Log.d("BootReceiver", "Rescheduled ${events.size} alarms")
                } catch (e: Exception) {
                    Log.e("BootReceiver", "Error rescheduling alarms: ${e.message}")
                }
            }
        }
    }
}
