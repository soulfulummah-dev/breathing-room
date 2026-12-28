package com.breathingroom.app.breathing

/** The breathing rhythms on offer. Each breath lasts 10 seconds, so every session still ends on a complete one. */
enum class Rhythm(val inSeconds: Int, val outSeconds: Int) {
    /** A longer breath out. */
    CALM(4, 6),

    /** The same time in and out. */
    EVEN(5, 5);

    val pattern = BreathPattern(inMillis = inSeconds * 1_000L, outMillis = outSeconds * 1_000L)
}