package com.breathingroom.app

import android.app.Application
import com.breathingroom.app.ui.BreathingScreen
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

class BreathingRoomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::breathingRoom)
    }
}

class LaunchActivity : SpatialLaunchActivity()

fun breathingRoom(scope: SpatialAppScope) =
    with(scope) { DefaultWindowContainer { PicoTheme { BreathingScreen() } } }
