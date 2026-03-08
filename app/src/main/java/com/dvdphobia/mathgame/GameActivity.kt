package com.dvdphobia.mathgame

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale
import kotlin.random.Random

class GameActivity : AppCompatActivity() {
    lateinit var textScore : TextView
    lateinit var textLife : TextView
    lateinit var textTime : TextView

    lateinit var textQuestion : TextView
    lateinit var editTextAnswer : EditText

    lateinit var buttonOK : Button
    lateinit var buttonNext : Button

    var correctAnswer = 0
    var userScore = 0
    var userLife = 3
    var operation = "+"
    
    lateinit var timer : CountDownTimer
    private val startTimerInMillis : Long = 60000
    var timeLeftInMillis : Long = startTimerInMillis


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)

        textScore = findViewById(R.id.textScore)
        textLife = findViewById(R.id.textViewLife)
        textTime = findViewById(R.id.textViewTime)

        textQuestion = findViewById(R.id.textViewQuestion)
        editTextAnswer = findViewById(R.id.editTextAnswer)
        buttonOK = findViewById(R.id.buttonOK)
        buttonNext = findViewById(R.id.buttonNext)

        operation = intent.getStringExtra("operation") ?: "+"

        gameContinue()

        buttonOK.setOnClickListener {
            val input = editTextAnswer.text.toString()

            if (input == "") {
                Toast.makeText(applicationContext, "Please write an answer or click the next button",
                    Toast.LENGTH_LONG).show()
            } else {
                pauseTimer()
                val userAnswer = input.toInt()

                if (userAnswer == correctAnswer) {
                    userScore = userScore + 10
                    textQuestion.text = "Congratulations, your answer is correct"
                    textScore.text = userScore.toString()
                } else {
                    userLife--
                    textQuestion.text = "Sorry, your answer is wrong"
                    textLife.text = userLife.toString()
                }
                
                if (userLife <= 0) {
                    val intent = Intent(this@GameActivity, ResultActivity::class.java)
                    intent.putExtra("score", userScore)
                    startActivity(intent)
                    finish()
                }
            }
        }

        buttonNext.setOnClickListener {
            resetTimer()
            gameContinue()
            editTextAnswer.setText("")
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun gameContinue() {
        val number1 = Random.nextInt(0, 100)
        val number2 = Random.nextInt(0, 100)

        when(operation) {
            "+" -> {
                textQuestion.text = "$number1 + $number2"
                correctAnswer = number1 + number2
            }
            "-" -> {
                // Ensure number1 is greater for simpler subtraction
                if (number1 >= number2) {
                    textQuestion.text = "$number1 - $number2"
                    correctAnswer = number1 - number2
                } else {
                    textQuestion.text = "$number2 - $number1"
                    correctAnswer = number2 - number1
                }
            }
            "*" -> {
                // Keep numbers smaller for multiplication
                val m1 = Random.nextInt(0, 20)
                val m2 = Random.nextInt(0, 20)
                textQuestion.text = "$m1 * $m2"
                correctAnswer = m1 * m2
            }
        }
        startTimer()
    }

    fun startTimer() {
        timer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateText()
            }

            override fun onFinish() {
                pauseTimer()
                resetTimer()
                updateText()
                userLife--
                textLife.text = userLife.toString()
                textQuestion.text = "Sorry, time is up!"
                
                if (userLife <= 0) {
                    val intent = Intent(this@GameActivity, ResultActivity::class.java)
                    intent.putExtra("score", userScore)
                    startActivity(intent)
                    finish()
                }
            }
        }.start()
    }

    fun updateText() {
        val remainingTime : Int = (timeLeftInMillis / 1000).toInt()
        textTime.text = String.format(Locale.getDefault(), "%02d", remainingTime)
    }

    fun pauseTimer() {
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    fun resetTimer() {
        pauseTimer()
        timeLeftInMillis = startTimerInMillis
        updateText()
    }
}