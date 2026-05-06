package com.example.tracknumbergame

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.tracknumbergame.app.AppStateManager
import com.example.tracknumbergame.game.GameActivity
import com.example.tracknumbergame.menu.LevelSelectActivity
import com.example.tracknumbergame.menu.SettingsActivity
import com.example.tracknumbergame.menu.ShopActivity
import com.example.tracknumbergame.menu.TutorialActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            startActivity(GameActivity.createIntent(this, "level_1"))
        }
        findViewById<Button>(R.id.btnLevelSelect).setOnClickListener {
            startActivity(Intent(this, LevelSelectActivity::class.java))
        }
        findViewById<Button>(R.id.btnTutorial).setOnClickListener {
            startActivity(Intent(this, TutorialActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.btnShop).setOnClickListener {
            startActivity(Intent(this, ShopActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val best = AppStateManager.progress.highScore
        findViewById<TextView>(R.id.tvHighScore).text =
            if (best > 0) "Best Score: $best" else "Best Score: —"
    }
}

