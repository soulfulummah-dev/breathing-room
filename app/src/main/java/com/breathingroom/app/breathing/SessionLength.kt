package com.breathingroom.app.breathing

/** The session lengths on offer. Each one is a whole number of 10-second breaths. */
enum class SessionLength(val minutes: Int) {
    ONE(1),
    THREE(3),
    FIVE(5);

    val millis: Long = minutes * 60_000L

    fun isOver(elapsedMillis: Long): Boolean = elapsedMillis >= millis

    /** Time left as minutes and seconds, for example 2:05. */
    fun timeLeft(elapsedMillis: Long): String {
        val seconds = ((millis - elapsedMillis).coerceIn(0, millis) + 999) / 1_000
        return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    }
}
