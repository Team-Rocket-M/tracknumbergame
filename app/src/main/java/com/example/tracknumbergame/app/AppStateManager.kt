package com.example.tracknumbergame.app

import android.content.Context
import android.content.SharedPreferences
import com.example.tracknumbergame.data.ProgressData

/**
 * Singleton that owns progress state backed by SharedPreferences.
 * Must be initialised once via [init] before any other call — done in EvonyRunnerApp.
 */
object AppStateManager {

    private lateinit var prefs: SharedPreferences
    private val _progress = ProgressData()

    val progress: ProgressData get() = _progress

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences("evony_runner_prefs", Context.MODE_PRIVATE)
        _progress.levelsUnlocked = prefs.getInt("levels_unlocked", 1)
        _progress.highScore = prefs.getInt("high_score", 0)
        prefs.all
            .filter { it.key.startsWith("stars_") }
            .forEach { (k, v) -> _progress.levelStars[k.removePrefix("stars_")] = v as Int }
    }

    /**
     * Called by ResultsActivity when a level run completes.
     * Saves new best stars, updates high score, and unlocks the next level.
     */
    fun onLevelComplete(levelId: String, stars: Int, score: Int, nextLevelId: String?) {
        val prevStars = _progress.levelStars[levelId] ?: 0
        if (stars > prevStars) {
            _progress.levelStars[levelId] = stars
        }
        if (score > _progress.highScore) {
            _progress.highScore = score
        }
        // Unlock next level when current is completed for the first time (any stars)
        val levelIndex = levelId.removePrefix("level_").toIntOrNull() ?: 1
        if (stars > 0 && levelIndex >= _progress.levelsUnlocked && nextLevelId != null) {
            _progress.levelsUnlocked = levelIndex + 1
        }
        saveProgress()
    }

    private fun saveProgress() {
        prefs.edit().apply {
            putInt("levels_unlocked", _progress.levelsUnlocked)
            putInt("high_score", _progress.highScore)
            _progress.levelStars.forEach { (k, v) -> putInt("stars_$k", v) }
            apply()
        }
    }
}

