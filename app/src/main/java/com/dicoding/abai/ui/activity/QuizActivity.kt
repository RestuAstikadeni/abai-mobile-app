package com.dicoding.abai.ui.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.dicoding.abai.R
import com.dicoding.abai.databinding.ActivityDashboardBinding
import com.dicoding.abai.databinding.ActivityQuizBinding
import com.dicoding.abai.helper.ConstantsObject
import com.dicoding.abai.response.DataItem
import com.dicoding.abai.response.DataItemQuiz
import com.dicoding.abai.viewmodel.QuizViewModel
import com.dicoding.abai.viewmodel.ReadingViewModel

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private val quizViewModel by viewModels<QuizViewModel>()
    private var currentQuestionIndex = 0
    private var questions: List<DataItemQuiz?>? = null
    private var correctAnswer: String? = null
    private var correctAnswersCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val storyId = intent.getIntExtra("storyId", -1)
        Log.d("QuizActivity", "Received Story ID: $storyId")

        if (storyId != -1) {
            quizViewModel.getQuizData(storyId)
        } else {
            Log.d("QuizActivity", "Story ID is not valid")
        }

        quizViewModel.quizData.observe(this) { response ->
            questions = response.data
            displayQuestion(currentQuestionIndex)
        }

        binding.buttonOptionOne.setOnClickListener { checkAnswer(binding.buttonOptionOne) }
        binding.buttonOptionTwo.setOnClickListener { checkAnswer(binding.buttonOptionTwo) }
        binding.buttonOptionThree.setOnClickListener { checkAnswer(binding.buttonOptionThree) }
        binding.buttonOptionFour.setOnClickListener { checkAnswer(binding.buttonOptionFour) }

        binding.tvNextQuestion.setOnClickListener {
            currentQuestionIndex++

            if (currentQuestionIndex < questions?.size ?: 0) {
                displayQuestion(currentQuestionIndex)
                if (currentQuestionIndex == questions?.size?.minus(1)) {
                    binding.tvNextQuestion.text = "Lihat Hasil Quiz"
                }
            } else {
                navigateToQuizResult()
            }
        }
    }

    private fun displayQuestion(index: Int) {
        questions?.get(index)?.let { question ->
            binding.tvQuizNumber.text = "${index + 1}/${questions?.size ?: 0}"
            binding.quizQuestion.text = question.question
            val choices = question.choices
            binding.buttonOptionOne.text = choices?.getOrNull(0)?.option
            binding.buttonOptionTwo.text = choices?.getOrNull(1)?.option
            binding.buttonOptionThree.text = choices?.getOrNull(2)?.option
            binding.buttonOptionFour.text = choices?.getOrNull(3)?.option
            correctAnswer = question.answer

            resetButtonColors()
        }
    }

    private fun checkAnswer(selectedButton: Button) {
        if (selectedButton.text.toString() == correctAnswer) {
            selectedButton.setBackgroundColor(Color.GREEN)
            binding.tvCorrectAnswer.text = "Yeay! Jawaban Anda benar"
            correctAnswersCount++
        } else {
            selectedButton.setBackgroundColor(Color.RED)
            highlightCorrectAnswer()
            binding.tvCorrectAnswer.text = "Aduh kurang tepat! Tetap Semangat!"
        }
    }

    private fun highlightCorrectAnswer() {
        when (correctAnswer) {
            binding.buttonOptionOne.text -> binding.buttonOptionOne.setBackgroundColor(Color.GREEN)
            binding.buttonOptionTwo.text -> binding.buttonOptionTwo.setBackgroundColor(Color.GREEN)
            binding.buttonOptionThree.text -> binding.buttonOptionThree.setBackgroundColor(Color.GREEN)
            binding.buttonOptionFour.text -> binding.buttonOptionFour.setBackgroundColor(Color.GREEN)
        }
    }

    private fun resetButtonColors() {
        binding.buttonOptionOne.setBackgroundColor(Color.LTGRAY)
        binding.buttonOptionTwo.setBackgroundColor(Color.LTGRAY)
        binding.buttonOptionThree.setBackgroundColor(Color.LTGRAY)
        binding.buttonOptionFour.setBackgroundColor(Color.LTGRAY)
    }

    private fun navigateToQuizResult() {
        val intent = Intent(this, QuizResultActivity::class.java)
        intent.putExtra("correctAnswersCount", correctAnswersCount)
        startActivity(intent)
        finish()
    }
}


