package com.focusbee.app.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(TimerSettings()) }

    LaunchedEffect(Unit) {
        store.settingsFlow.collect { settings = it }
    }

    fun save(updated: TimerSettings) {
        settings = updated
        scope.launch { store.saveSettings(updated) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingSlider(
                label = "Focus duration",
                value = settings.focusMinutes,
                range = 1..60,
                unit = "min",
                onValueChange = { save(settings.copy(focusMinutes = it)) }
            )
            SettingSlider(
                label = "Short break",
                value = settings.shortBreakMinutes,
                range = 1..30,
                unit = "min",
                onValueChange = { save(settings.copy(shortBreakMinutes = it)) }
            )
            SettingSlider(
                label = "Long break",
                value = settings.longBreakMinutes,
                range = 1..60,
                unit = "min",
                onValueChange = { save(settings.copy(longBreakMinutes = it)) }
            )
            SettingSlider(
                label = "Sessions before long break",
                value = settings.sessionsBeforeLongBreak,
                range = 1..8,
                unit = "sessions",
                onValueChange = { save(settings.copy(sessionsBeforeLongBreak = it)) }
            )
        }
    }
}

@Composable
private fun SettingSlider(
    label: String,
    value: Int,
    range: IntRange,
    unit: String,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text("$value $unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
