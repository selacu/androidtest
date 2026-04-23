package com.example.androidcal.data

import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {
    suspend fun insertEvent(event: Event): Long {
        return eventDao.insertEvent(event)
    }

    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(event)
    }

    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(event)
    }

    fun getEventsByDateRange(startDate: Long, endDate: Long): Flow<List<Event>> {
        return eventDao.getEventsByDateRange(startDate, endDate)
    }

    fun getEventsByDate(date: Long): Flow<List<Event>> {
        return eventDao.getEventsByDate(date)
    }

    fun getAllEvents(): Flow<List<Event>> {
        return eventDao.getAllEvents()
    }

    suspend fun getEventById(id: Long): Event? {
        return eventDao.getEventById(id)
    }
}
