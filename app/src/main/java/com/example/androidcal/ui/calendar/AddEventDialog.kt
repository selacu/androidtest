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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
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
import java.util.Calendar
import java.util.TreeSet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventDialog(
    initialDate: Calendar,
    onDismiss: () -> Unit,
    onConfirm: (title: String, time: Calendar, description: String, dates: List<Calendar>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    val normalizedInitialDate = normalizeDate(initialDate)
    var selectedDates by remember { mutableStateOf(TreeSet<Long>().apply {
        add(normalizedInitialDate.timeInMillis)
    }) }
    
    val timePickerState = rememberTimePickerState(
        initialHour = 9,
        initialMinute = 0,
        is24Hour = true
    )

    fun removeDate(dateMillis: Long) {
        if (selectedDates.size > 1) {
            val newSet = TreeSet(selectedDates)
            newSet.remove(dateMillis)
            selectedDates = newSet
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("选择时间") },
            text = {
                TimePicker(
                    state = timePickerState,
                    modifier = Modifier.padding(16.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("取消")
                }
            }
        )
    } else if (showDatePicker) {
        MultiDatePickerDialog(
            initialSelectedDates = selectedDates,
            onDismiss = { showDatePicker = false },
            onConfirm = { dates ->
                selectedDates = TreeSet(dates)
                showDatePicker = false
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("添加事项") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("标题 *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "时间",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            "时间: ${String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)}"
                        )
                    }

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "日期",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            "已选择 ${selectedDates.size} 个日期"
                        )
                    }

                    if (selectedDates.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "已选日期：",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            selectedDates.forEach { dateMillis ->
                                val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = formatDate(cal, "yyyy年MM月dd日"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    IconButton(
                                        onClick = { removeDate(dateMillis) },
                                        enabled = selectedDates.size > 1
                                    ) {
                                        Text(
                                            text = "×",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selectedDates.size > 1) 
                                                MaterialTheme.colorScheme.error 
                                            else 
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("事项内容") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotEmpty() && selectedDates.isNotEmpty()) {
                            val datesList = selectedDates.map { dateMillis ->
                                Calendar.getInstance().apply { timeInMillis = dateMillis }
                            }
                            val timeCal = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                set(Calendar.MINUTE, timePickerState.minute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            onConfirm(title, timeCal, description, datesList)
                        }
                    },
                    enabled = title.isNotEmpty() && selectedDates.isNotEmpty()
                ) {
                    Text("添加")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        )
    }
}

private fun normalizeDate(calendar: Calendar): Calendar {
    return (calendar.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiDatePickerDialog(
    initialSelectedDates: Set<Long>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Long>) -> Unit
) {
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDates by remember { mutableStateOf(TreeSet(initialSelectedDates)) }

    fun toggleDate(dateMillis: Long) {
        val newSet = TreeSet(selectedDates)
        if (newSet.contains(dateMillis)) {
            newSet.remove(dateMillis)
        } else {
            newSet.add(dateMillis)
        }
        selectedDates = newSet
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Column {
                Text("选择日期")
                Text(
                    text = "已选择 ${selectedDates.size} 个日期",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            currentMonth = (currentMonth.clone() as Calendar).apply {
                                add(Calendar.MONTH, -1)
                            }
                        }
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, "上月")
                    }
                    Text(
                        text = getMonthName(currentMonth),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = {
                            currentMonth = (currentMonth.clone() as Calendar).apply {
                                add(Calendar.MONTH, 1)
                            }
                        }
                    ) {
                        Icon(Icons.Default.KeyboardArrowRight, "下月")
                    }
                }

                DayHeaders()

                MultiDateCalendarGrid(
                    currentDate = currentMonth,
                    selectedDates = selectedDates,
                    onDateToggle = { dateMillis -> toggleDate(dateMillis) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedDates.isNotEmpty()) {
                    Text(
                        text = "提示：点击日期可选择/取消选择",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedDates) },
                enabled = selectedDates.isNotEmpty()
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun MultiDateCalendarGrid(
    currentDate: Calendar,
    selectedDates: Set<Long>,
    onDateToggle: (Long) -> Unit
) {
    val daysInMonth = getDaysInMonth(currentDate)
    val firstDayOfMonth = getFirstDayOfMonth(currentDate)
    val today = Calendar.getInstance()
    val todayMillis = getStartOfDay(today)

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
                    val dayMillis = getStartOfDay(dayCalendar)
                    val isSelected = selectedDates.contains(dayMillis)
                    val isTodayDate = dayMillis == todayMillis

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
                            .clickable(enabled = isCurrentMonth) {
                                if (isCurrentMonth) {
                                    onDateToggle(dayMillis)
                                }
                            },
                        contentAlignment = Alignment.Center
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
                    }
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
        }
    }
}