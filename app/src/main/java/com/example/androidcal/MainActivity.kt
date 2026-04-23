package com.example.androidcal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidcal.alarm.AlarmNotificationHelper
import com.example.androidcal.alarm.AlarmScheduler
import com.example.androidcal.data.AppDatabase
import com.example.androidcal.data.Event
import com.example.androidcal.data.EventRepository
import com.example.androidcal.ui.calendar.AddEventDialog
import com.example.androidcal.ui.calendar.MonthView
import com.example.androidcal.ui.calendar.WeekView
import com.example.androidcal.ui.calendar.YearView
import com.example.androidcal.ui.theme.AndroidcalTheme
import com.example.androidcal.viewmodel.CalendarViewMode
import com.example.androidcal.viewmodel.CalendarViewModel
import com.example.androidcal.viewmodel.CalendarViewModelFactory
import java.util.Calendar

data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val viewMode: CalendarViewMode
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        AlarmNotificationHelper.createNotificationChannel(this)
        
        val database = AppDatabase.getDatabase(this)
        val repository = EventRepository(database.eventDao())
        val alarmScheduler = AlarmScheduler(this)
        val viewModelFactory = CalendarViewModelFactory(repository, alarmScheduler)
        
        setContent {
            AndroidcalTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalendarApp(viewModelFactory)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarApp(
    viewModelFactory: CalendarViewModelFactory,
    modifier: Modifier = Modifier
) {
    val viewModel: CalendarViewModel = viewModel(factory = viewModelFactory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var showAddEventDialog by remember { mutableStateOf(false) }

    val navigationItems = listOf(
        NavigationItem("年", Icons.Default.CalendarToday, CalendarViewMode.YEAR),
        NavigationItem("月", Icons.Default.DateRange, CalendarViewMode.MONTH),
        NavigationItem("周", Icons.Default.CalendarViewWeek, CalendarViewMode.WEEK)
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                navigationItems.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        selected = uiState.viewMode == item.viewMode,
                        onClick = { viewModel.setViewMode(item.viewMode) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState.viewMode) {
            CalendarViewMode.YEAR -> {
                YearView(
                    currentDate = uiState.currentDate,
                    selectedDate = uiState.selectedDate,
                    events = uiState.events,
                    onDateSelected = { viewModel.selectDate(it) },
                    onPreviousClick = { viewModel.navigateToPrevious() },
                    onNextClick = { viewModel.navigateToNext() },
                    onAddEvent = { showAddEventDialog = true },
                    onDeleteEvent = { viewModel.deleteEvent(it) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            CalendarViewMode.MONTH -> {
                MonthView(
                    currentDate = uiState.currentDate,
                    selectedDate = uiState.selectedDate,
                    events = uiState.events,
                    onDateSelected = { viewModel.selectDate(it) },
                    onPreviousClick = { viewModel.navigateToPrevious() },
                    onNextClick = { viewModel.navigateToNext() },
                    onAddEvent = { showAddEventDialog = true },
                    onDeleteEvent = { viewModel.deleteEvent(it) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            CalendarViewMode.WEEK -> {
                WeekView(
                    currentDate = uiState.currentDate,
                    selectedDate = uiState.selectedDate,
                    events = uiState.events,
                    onDateSelected = { viewModel.selectDate(it) },
                    onPreviousClick = { viewModel.navigateToPrevious() },
                    onNextClick = { viewModel.navigateToNext() },
                    onAddEvent = { showAddEventDialog = true },
                    onDeleteEvent = { viewModel.deleteEvent(it) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showAddEventDialog) {
        AddEventDialog(
            selectedDate = uiState.selectedDate,
            onDismiss = { showAddEventDialog = false },
            onConfirm = { title, time, description, date ->
                viewModel.addEvent(title, time, description, date)
                showAddEventDialog = false
            }
        )
    }
}
