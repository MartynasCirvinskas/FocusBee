package com.focusbee.app.timer

enum class TimerPhase {
    FOCUS, SHORT_BREAK, LONG_BREAK;

    fun label(): String = when (this) {
        FOCUS -> "Focus"
        SHORT_BREAK -> "Short Break"
        LONG_BREAK -> "Long Break"
    }
}

enum class TimerStatus {
    IDLE, RUNNING, PAUSED
}

data class TimerUiState(
    val phase: TimerPhase = TimerPhase.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val timeLeftMs: Long = 25 * 60 * 1000L,
    val totalTimeMs: Long = 25 * 60 * 1000L,
    val completedSessions: Int = 0,
    val sessionsBeforeLongBreak: Int = 4
) {
    val progress: Float
        get() = if (totalTimeMs == 0L) 0f else timeLeftMs.toFloat() / totalTimeMs.toFloat()

    val formattedTime: String
        get() {
            val totalSeconds = timeLeftMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }

    val sessionDisplay: String
        get() = "Session ${(completedSessions % sessionsBeforeLongBreak) + 1} of $sessionsBeforeLongBreak"
}
