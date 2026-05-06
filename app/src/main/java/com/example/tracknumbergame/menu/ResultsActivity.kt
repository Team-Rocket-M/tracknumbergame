package com.example.tracknumbergame.menu

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.tracknumbergame.app.AppStateManager
import com.example.tracknumbergame.data.LevelRegistry
import com.example.tracknumbergame.game.GameResult

class ResultsActivity : SimpleMenuActivity() {

    override val titleText: String
        get() {
            val victory = intent.getBooleanExtra(EXTRA_VICTORY, false)
            val stars = computeStars()
            val starStr = "★".repeat(stars) + "☆".repeat(3 - stars)
            return if (victory) "VICTORY  $starStr" else "DEFEAT"
        }

    override val subtitleText: String
        get() {
            val victory  = intent.getBooleanExtra(EXTRA_VICTORY, false)
            val units    = intent.getIntExtra(EXTRA_UNITS_REMAINING, 0)
            val enemy    = intent.getIntExtra(EXTRA_ENEMY_UNITS, 0)
            val score    = intent.getIntExtra(EXTRA_SCORE, 0)
            val levelId  = intent.getStringExtra(EXTRA_LEVEL_ID) ?: "level_1"
            val levelNum = levelId.removePrefix("level_").toIntOrNull() ?: 1
            val summary  = if (victory)
                "You broke through the enemy line!"
            else
                "Your army was wiped out at the finish."
            return "Level $levelNum\n$summary\nUnits left: $units  |  Enemy: $enemy\nScore: $score"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)           // sets title/subtitle from above properties
        val victory = intent.getBooleanExtra(EXTRA_VICTORY, false)
        if (victory) {
            val stars   = computeStars()
            val levelId = intent.getStringExtra(EXTRA_LEVEL_ID) ?: "level_1"
            val score   = intent.getIntExtra(EXTRA_SCORE, 0)
            val next    = LevelRegistry.nextLevel(levelId)?.id
            AppStateManager.onLevelComplete(levelId, stars, score, next)
        }
    }

    private fun computeStars(): Int {
        if (!intent.getBooleanExtra(EXTRA_VICTORY, false)) return 0
        val units   = intent.getIntExtra(EXTRA_UNITS_REMAINING, 0)
        val start   = intent.getIntExtra(EXTRA_LEVEL_STARTING_UNITS, 12)
        val ratio   = units.toFloat() / start.toFloat()
        return when {
            ratio >= 0.5f  -> 3
            ratio >= 0.15f -> 2
            else           -> 1
        }
    }

    companion object {
        private const val EXTRA_VICTORY              = "extra_victory"
        private const val EXTRA_UNITS_REMAINING      = "extra_units_remaining"
        private const val EXTRA_ENEMY_UNITS          = "extra_enemy_units"
        private const val EXTRA_SCORE                = "extra_score"
        private const val EXTRA_LEVEL_ID             = "extra_level_id"
        private const val EXTRA_LEVEL_STARTING_UNITS = "extra_level_starting_units"

        fun createIntent(context: Context, result: GameResult): Intent =
            Intent(context, ResultsActivity::class.java)
                .putExtra(EXTRA_VICTORY,              result.victory)
                .putExtra(EXTRA_UNITS_REMAINING,      result.unitsRemaining)
                .putExtra(EXTRA_ENEMY_UNITS,          result.enemyUnits)
                .putExtra(EXTRA_SCORE,                result.score)
                .putExtra(EXTRA_LEVEL_ID,             result.levelId)
                .putExtra(EXTRA_LEVEL_STARTING_UNITS, result.levelStartingUnits)
    }
}
