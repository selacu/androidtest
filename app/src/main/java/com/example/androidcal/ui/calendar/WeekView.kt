package com.example.androidcal.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidcal.data.Event
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekView(
    currentDate: Calendar,
    selectedDate: Calendar,
    events: List<Event>,
    onDateSelected: (Calendar) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onAddEvent: () -> Unit,
    onDeleteEvent: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDateEvents by remember { mutableStateOf<List<Event>>(emptyList()) }

    LaunchedEffect(selectedDate, events) {
        val startOfDay = getStartOfDay(selectedDate)
        selectedDateEvents = events.filter { it.date == startOfDay }
    }

    val weekDays = remember(currentDate) {
        val cal = currentDate.clone() as Calendar
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        (0..6).map {
            val dayCal = cal.clone() as Calendar
            cal.add(Calendar.DAY_OF_WEEK, 1)
            dayCal
        }
    }

    val (weekStart, weekEnd) = getWeekRange(currentDate)

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousClick) {
                Icon(Icons.Default.KeyboardArrowLeft, "Previous")
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${formatDate(weekStart, "MM月dd日")} - ${formatDate(weekEnd, "MM月dd日, yyyy")}",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 16.sp
                )
            }
            IconButton(onClick = onNextClick) {
                Icon(Icons.Default.KeyboardArrowRight, "Next")
            }
        }

        WeekCalendarGrid(
            weekDays = weekDays,
            selectedDate = selectedDate,
            events = events,
            onDateSelected = { date ->
                onDateSelected(date)
                val startOfDay = getStartOfDay(date)
                selectedDateEvents = events.filter { it.date == startOfDay }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "选中: ${formatDate(selectedDate, "yyyy年MM月dd日")}",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onAddEvent) {
                Text("添加事项")
            }
        }

        if (selectedDateEvents.isNotEmpty()) {
            Text(
                text = "当日事项 (${selectedDateEvents.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(selectedDateEvents) { event ->
                    EventItem(
                        event = event,
                        onDelete = { onDeleteEvent(event) }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "当日暂无事项",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WeekCalendarGrid(
    weekDays: List<Calendar>,
    selectedDate: Calendar,
    events: List<Event>,
    onDateSelected: (Calendar) -> Unit
) {
    val dayNames = listOf("日", "一", "二", "三", "四", "五", "六")
    val today = Calendar.getInstance()

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        weekDays.forEachIndexed { index, dayCalendar ->
            val isSelected = isSameDay(dayCalendar, selectedDate)
            val isTodayDate = isSameDay(dayCalendar, today)
            val dayNumber = dayCalendar.get(Calendar.DAY_OF_MONTH)
            
            val startOfDay = getStartOfDay(dayCalendar)
            val hasEvents = events.any { it.date == startOfDay }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(4.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        when {
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> Color.Transparent
                        }
                    )
                    .clickable { onDateSelected(dayCalendar.clone() as Calendar) }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dayNames[index],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(
                            when {
                                isTodayDate -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            }
                        )
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayNumber.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isTodayDate) FontWeight.Bold else FontWeight.Normal,
                        color = if (isTodayDate) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (hasEvents) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}
