package com.focusbee.app

import com.focusbee.app.timer.TimerPhase
import com.focusbee.app.timer.TimerUiState
import org.junit.Assert.*
import org.junit.Test

class TimerViewModelTest {

    @Test
    fun `formattedTime formats correctly`() {
        val state = TimerUiState(timeLeftMs = 25 * 60 * 1000L)
        assertEquals("25:00", state.formattedTime)
    }

    @Test
    fun `formattedTime pads single digit seconds`() {
        val state = TimerUiState(timeLeftMs = 5 * 1000L)
        assertEquals("00:05", state.formattedTime)
    }

    @Test
    fun `progress is 1 at full time`() {
        val state = TimerUiState(timeLeftMs = 1000L, totalTimeMs = 1000L)
        assertEquals(1.0f, state.progress, 0.001f)
    }

    @Test
    fun `progress is 0 when no time left`() {
        val state = TimerUiState(timeLeftMs = 0L, totalTimeMs = 1000L)
        assertEquals(0.0f, state.progress, 0.001f)
    }

    @Test
    fun `sessionDisplay shows correct format`() {
        val state = TimerUiState(completedSessions = 0, sessionsBeforeLongBreak = 4)
        assertEquals("Session 1 of 4", state.sessionDisplay)
    }

    @Test
    fun `phase label returns correct string`() {
        assertEquals("Focus", TimerPhase.FOCUS.label())
        assertEquals("Short Break", TimerPhase.SHORT_BREAK.label())
        assertEquals("Long Break", TimerPhase.LONG_BREAK.label())
    }
}
