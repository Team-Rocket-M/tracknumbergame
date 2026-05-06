package com.example.tracknumbergame.data

import com.example.tracknumbergame.game.GateState

data class LevelConfig(
    val id: String,
    val displayName: String,
    val startingUnits: Int,
    val speedMultiplier: Float,
    val enemyStrength: Int,
    /** Each entry is one row of gates — one gate per lane. */
    val gateRows: List<List<GateRow>>,
    val finishProgress: Float = 1000f,
    val firstGateSpawnProgress: Float = 120f
) {
    data class GateRow(
        val operator: GateState.Operator,
        val modifier: Int
    )

    /** How many gate rows exist in this level. */
    val gateCount: Int get() = gateRows.size

    /**
     * Distance between consecutive gate spawns, calculated so all gate rows
     * fit evenly in the available track (from first spawn to the "no-spawn zone"
     * 80 units before the finish line).
     */
    val gateSpawnInterval: Float
        get() = (finishProgress - firstGateSpawnProgress - 80f) / gateCount.coerceAtLeast(1)

    /** 1-based ordinal derived from the id (e.g. "level_3" → 3). */
    val levelIndex: Int get() = id.removePrefix("level_").toIntOrNull() ?: 1
}

