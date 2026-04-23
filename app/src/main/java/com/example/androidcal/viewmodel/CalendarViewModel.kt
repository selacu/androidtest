package com.example.androidcal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidcal.alarm.AlarmScheduler
import com.example.androidcal.data.Event
import com.example.androidcal.data.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class CalendarViewMode {
    YEAR, MONTH, WEEK
}

data class CalendarUiState(
    val currentDate: Calendar = Calendar.getInstance(),
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val selectedDate: Calendar = Calendar.getInstance(),
    val events: List<Event> = emptyList(),
    val selectedDateEvents: List<Event> = emptyList()
)

class CalendarViewModel(
    private val repository: EventRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    private fun loadEvents() {
        val current = _uiState.value.currentDate
        val (startDate, endDate) = getDateRangeForViewMode(
            current,
            _uiState.value.viewMode
        )
        
        viewModelScope.launch {
            repository.getEventsByDateRange(startDate, endDate).collect { events ->
                _uiState.update { it.copy(events = events) }
            }
        }

        loadSelectedDateEvents()
    }

    private fun loadSelectedDateEvents() {
        val selectedDate = _uiState.value.selectedDate
        val startOfDay = getStartOfDay(selectedDate)
        val endOfDay = getEndOfDay(selectedDate)

        viewModelScope.launch {
            repository.getEventsByDateRange(startOfDay, endOfDay).collect { events ->
                _uiState.update { it.copy(selectedDateEvents = events) }
            }
        }
    }

    fun setViewMode(mode: CalendarViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
        loadEvents()
    }

    fun selectDate(date: Calendar) {
        _uiState.update { it.copy(selectedDate = date) }
        loadSelectedDateEvents()
    }

    fun navigateToPrevious() {
        val current = _uiState.value.currentDate.clone() as Calendar
        when (_uiState.value.viewMode) {
            CalendarViewMode.YEAR -> current.add(Calendar.YEAR, -1)
            CalendarViewMode.MONTH -> current.add(Calendar.MONTH, -1)
            CalendarViewMode.WEEK -> current.add(Calendar.WEEK_OF_YEAR, -1)
        }
        _uiState.update { it.copy(currentDate = current) }
        loadEvents()
    }

    fun navigateToNext() {
        val current = _uiState.value.currentDate.clone() as Calendar
        when (_uiState.value.viewMode) {
            CalendarViewMode.YEAR -> current.add(Calendar.YEAR, 1)
            CalendarViewMode.MONTH -> current.add(Calendar.MONTH, 1)
            CalendarViewMode.WEEK -> current.add(Calendar.WEEK_OF_YEAR, 1)
        }
        _uiState.update { it.copy(currentDate = current) }
        loadEvents()
    }

    fun addEvent(title: String, time: Calendar, description: String, date: Calendar) {
        val event = Event(
            title = title,
            time = time.timeInMillis,
            description = description,
            date = getStartOfDay(date),
            id = 0
        )
        viewModelScope.launch {
            val eventId = repository.insertEvent(event)
            val eventWithId = event.copy(id = eventId)
            alarmScheduler.scheduleAlarm(eventWithId)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            alarmScheduler.cancelAlarm(event.id)
        }
    }

    private fun getDateRangeForViewMode(date: Calendar, mode: CalendarViewMode): Pair<Long, Long> {
        val calendar = date.clone() as Calendar
        return when (mode) {
            CalendarViewMode.YEAR -> {
                calendar.set(Calendar.MONTH, Calendar.JANUARY)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                val start = getStartOfDay(calendar)
                calendar.set(Calendar.MONTH, Calendar.DECEMBER)
                calendar.set(Calendar.DAY_OF_MONTH, 31)
                val end = getEndOfDay(calendar)
                start to end
            }
            CalendarViewMode.MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                val start = getStartOfDay(calendar)
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                val end = getEndOfDay(calendar)
                start to end
            }
            CalendarViewMode.WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                val start = getStartOfDay(calendar)
                calendar.add(Calendar.DAY_OF_WEEK, 6)
                val end = getEndOfDay(calendar)
                start to end
            }
        }
    }

    private fun getStartOfDay(calendar: Calendar): Long {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfDay(calendar: Calendar): Long {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun getEventsForDate(date: Calendar): List<Event> {
        val startOfDay = getStartOfDay(date)
        return _uiState.value.events.filter { it.date == startOfDay }
    }
}
