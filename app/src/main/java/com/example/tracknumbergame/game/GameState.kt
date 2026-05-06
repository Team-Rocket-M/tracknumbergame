package com.example.tracknumbergame.game

import com.example.tracknumbergame.app.GameConfig

enum class GamePhase {
    RUNNING,
    BATTLE,
    FINISHED
}

data class GameResult(
    val victory: Boolean,
    val unitsRemaining: Int,
    val enemyUnits: Int,
    val score: Int,
    val levelId: String = "level_1",
    val levelStartingUnits: Int = 12
)

data class GameState(
    var laneIndex: Int = GameConfig.centerLane,
    var progress: Float = 0f,
    var score: Int = 0,
    var speed: Float = GameConfig.baseSpeed,
    var gameOver: Boolean = false,
    var phase: GamePhase = GamePhase.RUNNING,
    var nextGateSpawnProgress: Float = GameConfig.firstGateSpawnProgress,
    var nextGateRowId: Int = 0,
    var battleTickCounter: Int = 0,
    val gates: MutableList<GateState> = mutableListOf(),
    val player: PlayerState = PlayerState(),
    val level: LevelState = LevelState(),
    val enemy: EnemyState = EnemyState(),
    var result: GameResult? = null
) {
    fun moveLeft() {
        laneIndex = (laneIndex - 1).coerceAtLeast(GameConfig.leftLane)
    }

    fun moveRight() {
        laneIndex = (laneIndex + 1).coerceAtMost(GameConfig.rightLane)
    }
}

