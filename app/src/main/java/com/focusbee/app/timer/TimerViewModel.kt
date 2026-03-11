package com.focusbee.app.timer

import android.app.Application
import android.content.Intent
import android.os.CountDownTimer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusbee.app.service.TimerService
import com.focusbee.app.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application)
    private var countDownTimer: CountDownTimer? = null

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = settingsStore.settingsFlow.first()
            val focusMs = settings.focusMinutes * 60 * 1000L
            _uiState.value = _uiState.value.copy(
                timeLeftMs = focusMs,
                totalTimeMs = focusMs,
                sessionsBeforeLongBreak = settings.sessionsBeforeLongBreak
            )
        }
    }

    fun start() {
        val state = _uiState.value
        if (state.status == TimerStatus.RUNNING) return

        _uiState.value = state.copy(status = TimerStatus.RUNNING)
        startServiceNotification()

        countDownTimer = object : CountDownTimer(state.timeLeftMs, 100L) {
            override fun onTick(millisUntilFinished: Long) {
                _uiState.value = _uiState.value.copy(timeLeftMs = millisUntilFinished)
            }

            override fun onFinish() {
                onTimerFinish()
            }
        }.start()
    }

    fun pause() {
        countDownTimer?.cancel()
        countDownTimer = null
        _uiState.value = _uiState.value.copy(status = TimerStatus.PAUSED)
        stopServiceNotification()
    }

    fun reset() {
        countDownTimer?.cancel()
        countDownTimer = null
        viewModelScope.launch {
            val settings = settingsStore.settingsFlow.first()
            val ms = phaseDurationMs(settings, _uiState.value.phase)
            _uiState.value = _uiState.value.copy(
                status = TimerStatus.IDLE,
                timeLeftMs = ms,
                totalTimeMs = ms
            )
        }
        stopServiceNotification()
    }

    private fun onTimerFinish() {
        countDownTimer = null
        val state = _uiState.value
        val newCompleted = if (state.phase == TimerPhase.FOCUS) state.completedSessions + 1 else state.completedSessions

        val nextPhase = when (state.phase) {
            TimerPhase.FOCUS -> {
                if (newCompleted % state.sessionsBeforeLongBreak == 0) TimerPhase.LONG_BREAK
                else TimerPhase.SHORT_BREAK
            }
            TimerPhase.SHORT_BREAK, TimerPhase.LONG_BREAK -> TimerPhase.FOCUS
        }

        viewModelScope.launch {
            val settings = settingsStore.settingsFlow.first()
            val nextMs = phaseDurationMs(settings, nextPhase)
            _uiState.value = state.copy(
                phase = nextPhase,
                status = TimerStatus.IDLE,
                timeLeftMs = nextMs,
                totalTimeMs = nextMs,
                completedSessions = newCompleted
            )
        }
        stopServiceNotification()
    }

    private fun phaseDurationMs(settings: com.focusbee.app.settings.TimerSettings, phase: TimerPhase): Long {
        return when (phase) {
            TimerPhase.FOCUS -> settings.focusMinutes * 60 * 1000L
            TimerPhase.SHORT_BREAK -> settings.shortBreakMinutes * 60 * 1000L
            TimerPhase.LONG_BREAK -> settings.longBreakMinutes * 60 * 1000L
        }
    }

    private fun startServiceNotification() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, TimerService::class.java).apply {
            action = TimerService.ACTION_START
            putExtra(TimerService.EXTRA_PHASE, _uiState.value.phase.name)
            putExtra(TimerService.EXTRA_TIME_MS, _uiState.value.timeLeftMs)
        }
        ctx.startForegroundService(intent)
    }

    private fun stopServiceNotification() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        ctx.startService(intent)
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }
}
