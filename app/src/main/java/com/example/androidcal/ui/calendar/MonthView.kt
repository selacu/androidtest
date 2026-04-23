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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidcal.data.Event
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthView(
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
    var showEvents by remember { mutableStateOf(false) }
    var selectedDateEvents by remember { mutableStateOf<List<Event>>(emptyList()) }

    LaunchedEffect(selectedDate, events) {
        val startOfDay = getStartOfDay(selectedDate)
        selectedDateEvents = events.filter { it.date == startOfDay }
        showEvents = selectedDateEvents.isNotEmpty()
    }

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
            Text(
                text = getMonthName(currentDate),
                style = MaterialTheme.typography.titleLarge,
                fontSize = 20.sp
            )
            IconButton(onClick = onNextClick) {
                Icon(Icons.Default.KeyboardArrowRight, "Next")
            }
        }

        DayHeaders()

        MonthCalendarGrid(
            currentDate = currentDate,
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
fun DayHeaders() {
    val dayNames = listOf("日", "一", "二", "三", "四", "五", "六")
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        dayNames.forEach { day ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MonthCalendarGrid(
    currentDate: Calendar,
    selectedDate: Calendar,
    events: List<Event>,
    onDateSelected: (Calendar) -> Unit
) {
    val daysInMonth = getDaysInMonth(currentDate)
    val firstDayOfMonth = getFirstDayOfMonth(currentDate)
    val today = Calendar.getInstance()

    val calendar = currentDate.clone() as Calendar
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.add(Calendar.DAY_OF_MONTH, -(firstDayOfMonth - 1))

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        for (week in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                for (day in 0 until 7) {
                    val dayCalendar = calendar.clone() as Calendar
                    val dayNumber = dayCalendar.get(Calendar.DAY_OF_MONTH)
                    val isCurrentMonth = dayCalendar.get(Calendar.MONTH) == currentDate.get(Calendar.MONTH)
                    val isSelected = isSameDay(dayCalendar, selectedDate)
                    val isTodayDate = isSameDay(dayCalendar, today)
                    
                    val startOfDay = getStartOfDay(dayCalendar)
                    val hasEvents = events.any { it.date == startOfDay }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isTodayDate -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable { onDateSelected(dayCalendar.clone() as Calendar) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dayNumber.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = if (isTodayDate) FontWeight.Bold else FontWeight.Normal
                            )
                            if (hasEvents && isCurrentMonth) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                            }
                        }
                    }
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
        }
    }
}

@Composable
fun EventItem(
    event: Event,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTime(event.time),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (event.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
