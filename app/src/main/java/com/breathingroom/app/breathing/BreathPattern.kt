package com.breathingroom.app.breathing

import kotlin.math.PI
import kotlin.math.cos

enum class BreathPhase {
    IN,
    OUT
}

/**
 * One moment of the breathing rhythm.
 *
 * @property fullness how full the breath is, from 0 (empty) to 1 (full).
 * @property secondsLeft whole seconds left in this phase, counting down to 1.
 */
data class BreathMoment(val phase: BreathPhase, val fullness: Float, val secondsLeft: Int)

/** A repeating breath. The default is 4 seconds in and 6 seconds out, six breaths a minute. */
class BreathPattern(private val inMillis: Long = 4_000, private val outMillis: Long = 6_000) {

    init {
        require(inMillis > 0 && outMillis > 0) { "Both phases must last longer than zero" }
    }

    /** How many complete breaths fit in this time. */
    fun breathsIn(millis: Long): Int = (millis.coerceAtLeast(0) / (inMillis + outMillis)).toInt()

    fun at(elapsedMillis: Long): BreathMoment {
        val position = elapsedMillis.coerceAtLeast(0) % (inMillis + outMillis)
        return if (position < inMillis) {
            BreathMoment(
                phase = BreathPhase.IN,
                fullness = ease(position, inMillis),
                secondsLeft = secondsLeft(inMillis - position)
            )
        } else {
            val outPosition = position - inMillis
            BreathMoment(
                phase = BreathPhase.OUT,
                fullness = 1f - ease(outPosition, outMillis),
                secondsLeft = secondsLeft(outMillis - outPosition)
            )
        }
    }

    /** Slow at both ends, so the orb never changes direction with a jolt. */
    private fun ease(position: Long, length: Long): Float =
        ((1 - cos(PI * position / length)) / 2).toFloat()

    private fun secondsLeft(millis: Long): Int = ((millis + 999) / 1_000).toInt()
}
