package com.breathingroom.app.breathing

import org.junit.Assert.assertEquals
import org.junit.Test

class RhythmTest {
    @Test
    fun everyRhythmEndsEverySessionOnACompleteBreath() {
        for (rhythm in Rhythm.entries) {
            for (length in SessionLength.entries) {
                assertEquals(rhythm.pattern.at(0), rhythm.pattern.at(length.millis))
            }
        }
    }

    @Test
    fun evenRhythmTurnsAfterFiveSeconds() {
        assertEquals(BreathPhase.IN, Rhythm.EVEN.pattern.at(4_999).phase)
        assertEquals(BreathMoment(BreathPhase.OUT, 1f, 5), Rhythm.EVEN.pattern.at(5_000))
    }

    @Test
    fun calmRhythmBreathesOutForLonger() {
        assertEquals(BreathMoment(BreathPhase.OUT, 1f, 6), Rhythm.CALM.pattern.at(4_000))
    }
}