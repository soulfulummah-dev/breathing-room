package com.breathingroom.app.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breathingroom.app.R
import com.breathingroom.app.breathing.BreathClock
import com.breathingroom.app.breathing.BreathPattern
import com.breathingroom.app.breathing.BreathPhase
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.layout.requiredDepth

@Composable
fun BreathingScreen() {
    val pattern = remember { BreathPattern() }
    val clock = remember { BreathClock() }
    val orb = remember { Orb() }
    var running by remember { mutableStateOf(false) }
    // Only what the text needs, so the panel redraws once a second and not on every frame.
    var prompt by remember { mutableStateOf<Pair<BreathPhase, Int>?>(null) }

    LaunchedEffect(running) {
        while (running) {
            withFrameMillis {
                val moment = pattern.at(clock.elapsed(SystemClock.uptimeMillis()))
                orb.setFullness(moment.fullness)
                prompt = moment.phase to moment.secondsLeft
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        SpatialView(
            modifier = Modifier.fillMaxWidth().height(480.dp).requiredDepth(400.dp),
            initial = { content, _ -> content.addEntity(orb.entity) }
        )
        Text(text = promptText(prompt), fontSize = 32.sp)
        Button(
            modifier = Modifier.size(width = 180.dp, height = 60.dp),
            onClick = {
                val now = SystemClock.uptimeMillis()
                if (running) clock.pause(now) else clock.start(now)
                running = !running
            }
        ) {
            Text(
                text = stringResource(if (running) R.string.pause else R.string.start),
                fontSize = 20.sp
            )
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
