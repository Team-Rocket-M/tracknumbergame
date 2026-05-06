package com.example.tracknumbergame.data

import com.example.tracknumbergame.data.LevelConfig
import com.example.tracknumbergame.game.GateState

object LevelRegistry {

    private val A = GateState.Operator.ADD
    private val S = GateState.Operator.SUBTRACT
    private val M = GateState.Operator.MULTIPLY

    private fun row(vararg gates: Pair<GateState.Operator, Int>): List<LevelConfig.GateRow> =
        gates.map { LevelConfig.GateRow(it.first, it.second) }

    val ALL: List<LevelConfig> = listOf(

        // ── Level 1 — The Vanguard ────────────────────────────────────────
        // Easy introduction: mostly additive gates, gentle enemy.
        LevelConfig(
            id = "level_1",
            displayName = "The Vanguard",
            startingUnits = 12,
            speedMultiplier = 1.0f,
            enemyStrength = 20,
            gateRows = listOf(
                row(A to 5,  A to 8,  A to 3),
                row(M to 2,  A to 6,  A to 4),
                row(A to 7,  M to 2,  A to 5),
                row(A to 10, A to 6,  S to 2)
            )
        ),

        // ── Level 2 — The Valley ──────────────────────────────────────────
        // Mixed gates — some traps start appearing.
        LevelConfig(
            id = "level_2",
            displayName = "The Valley",
            startingUnits = 12,
            speedMultiplier = 1.0f,
            enemyStrength = 28,
            gateRows = listOf(
                row(A to 6,  S to 3,  M to 2),
                row(M to 2,  A to 8,  S to 5),
                row(A to 5,  M to 3,  S to 4),
                row(A to 9,  S to 6,  M to 2),
                row(M to 2,  A to 7,  S to 3)
            )
        ),

        // ── Level 3 — The Gauntlet ────────────────────────────────────────
        // Risk/reward gates; speed bumped up slightly.
        LevelConfig(
            id = "level_3",
            displayName = "The Gauntlet",
            startingUnits = 10,
            speedMultiplier = 1.1f,
            enemyStrength = 36,
            gateRows = listOf(
                row(M to 3,  S to 6,  A to 8),
                row(S to 4,  M to 2,  A to 10),
                row(A to 12, S to 8,  M to 2),
                row(M to 3,  A to 9,  S to 7),
                row(S to 5,  A to 14, M to 2),
                row(M to 3,  S to 9,  A to 11)
            )
        ),

        // ── Level 4 — The Siege ───────────────────────────────────────────
        // Mostly bad choices, strong enemy — careful picking required.
        LevelConfig(
            id = "level_4",
            displayName = "The Siege",
            startingUnits = 10,
            speedMultiplier = 1.15f,
            enemyStrength = 46,
            gateRows = listOf(
                row(S to 8,  M to 2,  S to 6),
                row(A to 15, S to 10, S to 7),
                row(S to 5,  S to 9,  M to 2),
                row(M to 3,  S to 12, A to 10),
                row(S to 8,  A to 18, S to 11),
                row(M to 2,  S to 10, S to 7),
                row(S to 6,  M to 3,  S to 9)
            )
        ),

        // ── Level 5 — The Final Stand ─────────────────────────────────────
        // Brutal gauntlet — very few safe gates, enemy is a wall of steel.
        LevelConfig(
            id = "level_5",
            displayName = "The Final Stand",
            startingUnits = 8,
            speedMultiplier = 1.2f,
            enemyStrength = 60,
            gateRows = listOf(
                row(S to 10, M to 3,  S to 8),
                row(A to 20, S to 15, S to 12),
                row(M to 2,  S to 12, S to 10),
                row(S to 9,  A to 22, M to 2),
                row(M to 4,  S to 18, S to 14),
                row(S to 11, M to 3,  S to 15),
                row(A to 25, S to 20, M to 2),
                row(M to 3,  S to 16, S to 13)
            )
        )
    )

    fun byId(id: String): LevelConfig = ALL.firstOrNull { it.id == id } ?: ALL[0]

    fun nextLevel(currentId: String): LevelConfig? {
        val idx = ALL.indexOfFirst { it.id == currentId }
        return if (idx >= 0 && idx < ALL.lastIndex) ALL[idx + 1] else null
    }
}

