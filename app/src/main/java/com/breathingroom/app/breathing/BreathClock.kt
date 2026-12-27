package com.breathingroom.app.breathing

/** Counts breathing time and stops counting while paused. The caller supplies the current time. */
class BreathClock {
    private var savedMillis = 0L
    private var startedAt: Long? = null

    fun start(nowMillis: Long) {
        if (startedAt == null) startedAt = nowMillis
    }

    fun pause(nowMillis: Long) {
        savedMillis = elapsed(nowMillis)
        startedAt = null
    }

    fun reset() {
        savedMillis = 0L
        startedAt = null
    }

    fun elapsed(nowMillis: Long): Long = savedMillis + (startedAt?.let { nowMillis - it } ?: 0L)
}
