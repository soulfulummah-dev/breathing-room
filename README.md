# Breathing Room

A small spatial app for PICO OS 6. One floating orb grows as you breathe in and shrinks as you breathe out.

## What is written so far

- A 3D orb that follows a slow rhythm
- Two rhythms to choose from: 4 seconds in and 6 out, or 5 in and 5 out
- A prompt with a countdown
- Start and Pause, which continue from where you stopped
- Sessions of 1, 3 or 5 minutes with the time left, always ending on a complete breath
- A finish message with the number of breaths you took, and a button to go again
- Tests for the rhythm, the timer and the sessions

## What is not done yet

- **The app builds, but it has not been run on a headset or emulator yet.**

## Build it

You need JDK 17 and the Android SDK (platform 35).

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Built with

Kotlin, PICO Spatial SDK 6.3.4 and Spatial UI. The project setup follows PICO's open-source Spatial SDK samples. The code is written with Claude Code (Claude Opus 5.6).

## Please note

This is a relaxation app, not medical care. If you feel dizzy or short of breath, stop and breathe normally.
