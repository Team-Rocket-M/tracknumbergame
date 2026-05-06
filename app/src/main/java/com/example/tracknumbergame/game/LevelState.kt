package com.example.tracknumbergame.game

data class LevelState(
    var levelIndex: Int = 1,
    var finished: Boolean = false,
    var enemiesDefeated: Int = 0
)

