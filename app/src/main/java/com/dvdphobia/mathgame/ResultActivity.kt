package com.dvdphobia.mathgame

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ResultActivity : AppCompatActivity() {

    lateinit var resultScore: TextView
    lateinit var highScoreText: TextView
    lateinit var resultMessage: TextView
    lateinit var playAgain: Button
    lateinit var exit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_result)

        resultScore = findViewById(R.id.textViewScore)
        resultMessage = findViewById(R.id.textViewResult)
        playAgain = findViewById(R.id.buttonPlayAgain)
        exit = findViewById(R.id.buttonExit)
        
        // We'll use the same ID for high score but we need to make sure it exists in layout
        // For now, let's just use the logic
        
        val score = intent.getIntExtra("score", 0)
        resultScore.text = "Your Score: $score"

        // High Score Logic
        val sharedPreferences = getSharedPreferences("MathGame", Context.MODE_PRIVATE)
        val highScore = sharedPreferences.getInt("highScore", 0)

        if (score > highScore) {
            sharedPreferences.edit().putInt("highScore", score).apply()
            resultMessage.text = "New High Score! Congratulations!"
        } else if (score <= 0) {
            resultMessage.text = "Game Over!"
        } else {
            resultMessage.text = "Congratulations! You did great."
        }

        playAgain.setOnClickListener {
            val intent = Intent(this@ResultActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        exit.setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}