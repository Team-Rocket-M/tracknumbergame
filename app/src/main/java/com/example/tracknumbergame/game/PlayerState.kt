package com.example.tracknumbergame.game

import com.example.tracknumbergame.app.GameConfig

data class PlayerState(
    var x: Float = 0f,
    var y: Float = 0f,
    var power: Int = 1,
    var units: Int = GameConfig.startingUnits
)

