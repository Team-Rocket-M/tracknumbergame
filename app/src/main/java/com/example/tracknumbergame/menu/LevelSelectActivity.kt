package com.example.tracknumbergame.menu

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.tracknumbergame.R
import com.example.tracknumbergame.app.AppStateManager
import com.example.tracknumbergame.data.LevelRegistry
import com.example.tracknumbergame.game.GameActivity

class LevelSelectActivity : AppCompatActivity() {

    private lateinit var levelList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_select)
        levelList = findViewById(R.id.llLevelList)
        findViewById<Button>(R.id.btnLevelBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        buildLevelList()
    }

    private fun buildLevelList() {
        levelList.removeAllViews()
        val progress = AppStateManager.progress
        val marginPx = (12 * resources.displayMetrics.density).toInt()

        LevelRegistry.ALL.forEachIndexed { index, level ->
            val isUnlocked = (index + 1) <= progress.levelsUnlocked
            val stars = progress.levelStars[level.id] ?: 0
            val starStr = "★".repeat(stars) + "☆".repeat(3 - stars)

            val label = if (isUnlocked) {
                "LVL ${index + 1}  ${level.displayName}   $starStr"
            } else {
                "⬛  Level ${index + 1} — Locked"
            }

            val btn = Button(this).apply {
                text = label
                isEnabled = isUnlocked
                textSize = 15f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = marginPx }

                setOnClickListener {
                    startActivity(GameActivity.createIntent(this@LevelSelectActivity, level.id))
                }
            }
            levelList.addView(btn)
        }
    }
}
