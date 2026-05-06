package com.example.tracknumbergame.app

import com.example.tracknumbergame.data.ProgressData

data class AppState(
    var selectedLevelId: String = "level_1",
    var soundEnabled: Boolean = true,
    var musicEnabled: Boolean = true,
    var progressData: ProgressData = ProgressData()
)

