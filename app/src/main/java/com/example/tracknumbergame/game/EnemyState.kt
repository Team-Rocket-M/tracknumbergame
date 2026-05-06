package com.example.tracknumbergame.game

import com.example.tracknumbergame.app.GameConfig

data class EnemyState(
    var units: Int = GameConfig.battleEnemyUnits,
    var health: Int = GameConfig.battleEnemyUnits,
    var active: Boolean = false
)

