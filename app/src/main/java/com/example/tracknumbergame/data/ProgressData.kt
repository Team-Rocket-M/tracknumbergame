package com.example.tracknumbergame.data

data class ProgressData(
    var highScore: Int = 0,
    var levelsUnlocked: Int = 1,
    var totalCoins: Int = 0,
    val levelStars: MutableMap<String, Int> = mutableMapOf()
)

