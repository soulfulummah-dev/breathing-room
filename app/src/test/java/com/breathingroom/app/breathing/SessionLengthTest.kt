package com.breathingroom.app.breathing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionLengthTest {
    @Test
    fun countsDownFromTheFullLengthToZero() {
        assertEquals("3:00", SessionLength.THREE.timeLeft(0))
        assertEquals("2:05", SessionLength.THREE.timeLeft(55_000))
        assertEquals("0:01", SessionLength.THREE.timeLeft(179_999))
        assertEquals("0:00", SessionLength.THREE.timeLeft(200_000))
    }

    @Test
    fun endsExactlyOnTime() {
        assertFalse(SessionLength.ONE.isOver(59_999))
        assertTrue(SessionLength.ONE.isOver(60_000))
    }

    @Test
    fun everySessionEndsOnACompleteBreath() {
        for (length in SessionLength.entries) {
            assertEquals(BreathPattern().at(0), BreathPattern().at(length.millis))
        }
    }

    @Test
    fun countsTheBreathsInEachSession() {
        val counts = SessionLength.entries.map { BreathPattern().breathsIn(it.millis) }
        assertEquals(listOf(6, 18, 30), counts)
    }

    @Test
    fun onlyCompleteBreathsCount() {
        assertEquals(0, BreathPattern().breathsIn(9_999))
        assertEquals(1, BreathPattern().breathsIn(10_000))
    }

    @Test
    fun resetClearsTheClock() {
        val clock = BreathClock()
        clock.start(0)
        clock.reset()
        assertEquals(0, clock.elapsed(5_000))
    }
}
