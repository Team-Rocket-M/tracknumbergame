package com.example.tracknumbergame.game

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.tracknumbergame.R
import com.example.tracknumbergame.data.LevelRegistry
import com.example.tracknumbergame.menu.ResultsActivity

class GameActivity : AppCompatActivity(), GameView.Listener {
    private var resultsShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val levelId = intent.getStringExtra(EXTRA_LEVEL_ID) ?: "level_1"
        val levelConfig = LevelRegistry.byId(levelId)

        val container = findViewById<FrameLayout>(R.id.gameContainer)
        container.addView(GameView(this, levelConfig, this))
    }

    override fun onGameFinished(result: GameResult) {
        if (resultsShown) return
        resultsShown = true

        runOnUiThread {
            startActivity(ResultsActivity.createIntent(this, result))
            finish()
        }
    }

    companion object {
        private const val EXTRA_LEVEL_ID = "extra_level_id"

        fun createIntent(context: Context, levelId: String = "level_1"): Intent =
            Intent(context, GameActivity::class.java).putExtra(EXTRA_LEVEL_ID, levelId)
    }
}
