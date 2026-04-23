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
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun YearView(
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

    val months = listOf(
        "一月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "十一月", "十二月"
    )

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
                text = getYearName(currentDate),
                style = MaterialTheme.typography.titleLarge,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onNextClick) {
                Icon(Icons.Default.KeyboardArrowRight, "Next")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(months.chunked(2)) { rowMonths ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowMonths.forEach { monthName ->
                        val monthIndex = months.indexOf(monthName)
                        val monthCalendar = currentDate.clone() as Calendar
                        monthCalendar.set(Calendar.MONTH, monthIndex)
                        
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            MiniMonthView(
                                monthName = monthName,
                                monthCalendar = monthCalendar,
                                selectedDate = selectedDate,
                                events = events,
                                onDateSelected = { date ->
                                    onDateSelected(date)
                                    val startOfDay = getStartOfDay(date)
                                    selectedDateEvents = events.filter { it.date == startOfDay }
                                }
                            )
                        }
                    }
                    if (rowMonths.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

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
                    .height(150.dp)
            ) {
                items(selectedDateEvents) { event ->
                    EventItem(
                        event = event,
                        onDelete = { onDeleteEvent(event) }
                    )
                }
            }
        }
    }
}

@Composable
fun MiniMonthView(
    monthName: String,
    monthCalendar: Calendar,
    selectedDate: Calendar,
    events: List<Event>,
    onDateSelected: (Calendar) -> Unit
) {
    val daysInMonth = getDaysInMonth(monthCalendar)
    val firstDayOfMonth = getFirstDayOfMonth(monthCalendar)
    val today = Calendar.getInstance()

    val calendar = monthCalendar.clone() as Calendar
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.add(Calendar.DAY_OF_MONTH, -(firstDayOfMonth - 1))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = monthName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            val dayNames = listOf("日", "一", "二", "三", "四", "五", "六")
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                dayNames.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            for (week in 0 until 6) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (day in 0 until 7) {
                        val dayCalendar = calendar.clone() as Calendar
                        val dayNumber = dayCalendar.get(Calendar.DAY_OF_MONTH)
                        val isCurrentMonth = dayCalendar.get(Calendar.MONTH) == monthCalendar.get(Calendar.MONTH)
                        val isSelected = isSameDay(dayCalendar, selectedDate)
                        val isTodayDate = isSameDay(dayCalendar, today)

                        val startOfDay = getStartOfDay(dayCalendar)
                        val hasEvents = events.any { it.date == startOfDay }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected && isCurrentMonth -> MaterialTheme.colorScheme.primary
                                        isTodayDate && isCurrentMonth -> MaterialTheme.colorScheme.primaryContainer
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(enabled = isCurrentMonth) {
                                    if (isCurrentMonth) {
                                        onDateSelected(dayCalendar.clone() as Calendar)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = when {
                                        isSelected && isCurrentMonth -> MaterialTheme.colorScheme.onPrimary
                                        !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (isTodayDate && isCurrentMonth) FontWeight.Bold else FontWeight.Normal
                                )
                                if (hasEvents && isCurrentMonth) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(3.dp)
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
}
