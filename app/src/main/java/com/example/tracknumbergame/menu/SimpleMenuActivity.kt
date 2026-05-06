package com.example.tracknumbergame.menu

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.tracknumbergame.R

abstract class SimpleMenuActivity : AppCompatActivity() {
    abstract val titleText: String
    open val subtitleText: String = "Placeholder screen"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_menu)

        findViewById<TextView>(R.id.menuTitle).text = titleText
        findViewById<TextView>(R.id.menuSubtitle).text = subtitleText
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}

