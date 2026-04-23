package com.example.androidcal.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val time: Long,
    val description: String,
    val date: Long
) {
    fun getCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = this@Event.date
        }
    }
    
    fun getTimeCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = this@Event.time
        }
    }
}
