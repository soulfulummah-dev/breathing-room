package com.breathingroom.app.breathing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BreathTest {
    private val pattern = BreathPattern(inMillis = 4_000, outMillis = 6_000)

    @Test
    fun startsEmptyAndBreathingIn() {
        assertEquals(BreathMoment(BreathPhase.IN, 0f, 4), pattern.at(0))
    }

    @Test
    fun isFullWhenBreathingOutBegins() {
        assertEquals(BreathMoment(BreathPhase.OUT, 1f, 6), pattern.at(4_000))
    }

    @Test
    fun repeatsAfterOneFullBreath() {
        assertEquals(pattern.at(1_500), pattern.at(11_500))
    }

    @Test
    fun countdownNeverShowsZero() {
        for (millis in 0L until 10_000L) assertTrue(pattern.at(millis).secondsLeft >= 1)
    }

    @Test
    fun orbNeverJumpsBetweenFrames() {
        for (millis in 0L until 20_000L step 16) {
            val change = pattern.at(millis + 16).fullness - pattern.at(millis).fullness
            assertTrue("Jumped by $change at $millis ms", change in -0.01f..0.01f)
        }
    }

    @Test
    fun clockIgnoresTimeSpentPaused() {
        val clock = BreathClock()
        clock.start(1_000)
        clock.pause(3_000)
        assertEquals(2_000, clock.elapsed(60_000))
        clock.start(60_000)
        assertEquals(2_500, clock.elapsed(60_500))
    }
}
