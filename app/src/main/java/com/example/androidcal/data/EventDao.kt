package com.example.androidcal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Insert
    suspend fun insertEvent(event: Event): Long

    @Update
    suspend fun updateEvent(event: Event)

    @Delete
    suspend fun deleteEvent(event: Event)

    @Query("SELECT * FROM events WHERE date >= :startDate AND date < :endDate ORDER BY time ASC")
    fun getEventsByDateRange(startDate: Long, endDate: Long): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE date = :date ORDER BY time ASC")
    fun getEventsByDate(date: Long): Flow<List<Event>>

    @Query("SELECT * FROM events ORDER BY date ASC, time ASC")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getEventById(id: Long): Event?
}
