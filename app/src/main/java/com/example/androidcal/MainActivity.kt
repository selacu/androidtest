package com.example.androidcal

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
    
    private lateinit var alarmScheduler: AlarmScheduler
    
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            android.util.Log.d("MainActivity", "Notification permission granted")
        } else {
            android.util.Log.w("MainActivity", "Notification permission denied")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        AlarmNotificationHelper.createNotificationChannel(this)
        
        checkAndRequestNotificationPermission()
        checkAlarmPermission()
        
        val database = AppDatabase.getDatabase(this)
        val repository = EventRepository(database.eventDao())
        alarmScheduler = AlarmScheduler(this)
        val viewModelFactory = CalendarViewModelFactory(repository, alarmScheduler)
        
        setContent {
            AndroidcalTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalendarApp(
                        viewModelFactory = viewModelFactory,
                        canScheduleExactAlarms = { alarmScheduler.canScheduleExactAlarms() },
                        onOpenAlarmSettings = { openAlarmPermissionSettings() }
                    )
                }
            }
        }
    }
    
    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    android.util.Log.d("MainActivity", "Notification permission already granted")
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    android.util.Log.w("MainActivity", "Should show notification permission rationale")
                    requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
    
    private fun checkAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                android.util.Log.w("MainActivity", "Exact alarm permission not granted")
                // 这里可以显示一个对话框，引导用户去设置
            }
        }
    }
    
    private fun openAlarmPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarApp(
    viewModelFactory: CalendarViewModelFactory,
    canScheduleExactAlarms: () -> Boolean,
    onOpenAlarmSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: CalendarViewModel = viewModel(factory = viewModelFactory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAlarmPermissionDialog by remember { mutableStateOf(false) }
    var hasCheckedPermission by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasCheckedPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasCheckedPermission = true
            if (!canScheduleExactAlarms()) {
                showAlarmPermissionDialog = true
            }
        }
    }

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
                    selectedDateEvents = uiState.selectedDateEvents,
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
                    selectedDateEvents = uiState.selectedDateEvents,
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
                    selectedDateEvents = uiState.selectedDateEvents,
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
            initialDate = uiState.selectedDate,
            onDismiss = { showAddEventDialog = false },
            onConfirm = { title, time, description, dates ->
                viewModel.addEvents(title, time, description, dates)
                showAddEventDialog = false
            }
        )
    }

    if (showAlarmPermissionDialog) {
        AlarmPermissionDialog(
            onDismiss = { showAlarmPermissionDialog = false },
            onOpenSettings = {
                onOpenAlarmSettings()
                showAlarmPermissionDialog = false
            }
        )
    }
}

@Composable
fun AlarmPermissionDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "需要闹钟权限",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "为了确保您的事项提醒能在精确时间触发，需要授予\"闹钟和提醒\"权限。",
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "如果不授予此权限，提醒可能会延迟或在系统空闲时才触发。",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("前往设置")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("稍后再说")
            }
        }
    )
}
