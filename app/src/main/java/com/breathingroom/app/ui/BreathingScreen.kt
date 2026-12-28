package com.breathingroom.app.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breathingroom.app.R
import com.breathingroom.app.breathing.BreathClock
import com.breathingroom.app.breathing.BreathPhase
import com.breathingroom.app.breathing.Rhythm
import com.breathingroom.app.breathing.SessionLength
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.layout.requiredDepth

@Composable
fun BreathingScreen() {
    val clock = remember { BreathClock() }
    val orb = remember { Orb() }
    var running by remember { mutableStateOf(false) }
    var length by remember { mutableStateOf(SessionLength.ONE) }
    var rhythm by remember { mutableStateOf(Rhythm.CALM) }
    // Only what the text needs, so the panel redraws once a second and not on every frame.
    var prompt by remember { mutableStateOf<Pair<BreathPhase, Int>?>(null) }
    var timeLeft by remember { mutableStateOf(length.timeLeft(0)) }
    var finished by remember { mutableStateOf(false) }

    fun backToStart() {
        running = false
        finished = false
        clock.reset()
        orb.setFullness(0f)
        prompt = null
        timeLeft = length.timeLeft(0)
    }

    LaunchedEffect(running) {
        while (running) {
            withFrameMillis {
                val elapsed = clock.elapsed(SystemClock.uptimeMillis())
                if (length.isOver(elapsed)) {
                    backToStart()
                    finished = true
                } else {
                    val moment = rhythm.pattern.at(elapsed)
                    orb.setFullness(moment.fullness)
                    prompt = moment.phase to moment.secondsLeft
                    timeLeft = length.timeLeft(elapsed)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        SpatialView(
            modifier = Modifier.fillMaxWidth().height(420.dp).requiredDepth(400.dp),
            initial = { content, _ -> content.addEntity(orb.entity) }
        )
        Text(
            text = if (finished) stringResource(R.string.finished) else promptText(prompt),
            fontSize = 32.sp
        )
        Text(
            text =
                if (finished) {
                    stringResource(R.string.finished_detail, rhythm.pattern.breathsIn(length.millis))
                } else {
                    timeLeft
                },
            fontSize = 20.sp
        )
        ChoiceRow(
            choices = Rhythm.entries,
            selected = rhythm,
            enabled = !running,
            label = { stringResource(R.string.rhythm, it.inSeconds, it.outSeconds) },
            onSelect = {
                rhythm = it
                backToStart()
            }
        )
        ChoiceRow(
            choices = SessionLength.entries,
            selected = length,
            enabled = !running,
            label = { stringResource(R.string.minutes, it.minutes) },
            onSelect = {
                length = it
                backToStart()
            }
        )
        Button(
            modifier = Modifier.size(width = 180.dp, height = 60.dp),
            onClick = {
                val now = SystemClock.uptimeMillis()
                if (running) clock.pause(now) else clock.start(now)
                running = !running
                finished = false
            }
        ) {
            Text(
                text =
                    stringResource(
                        when {
                            running -> R.string.pause
                            finished -> R.string.go_again
                            else -> R.string.start
                        }
                    ),
                fontSize = 20.sp
            )
        }
    }
}

/** A row of buttons with one choice selected. */
@Composable
private fun <T> ChoiceRow(
    choices: List<T>,
    selected: T,
    enabled: Boolean,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (choice in choices) {
            val isSelected = choice == selected
            Button(
                modifier = Modifier.size(width = 140.dp, height = 48.dp),
                enabled = enabled,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color.White else Color.Transparent,
                        contentColor = if (isSelected) Color.Black else Color.White
                    ),
                onClick = { onSelect(choice) }
            ) {
                Text(text = label(choice), fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun promptText(prompt: Pair<BreathPhase, Int>?): String {
    if (prompt == null) return stringResource(R.string.ready)
    val (phase, secondsLeft) = prompt
    return when (phase) {
        BreathPhase.IN -> stringResource(R.string.breathe_in, secondsLeft)
        BreathPhase.OUT -> stringResource(R.string.breathe_out, secondsLeft)
    }
}
