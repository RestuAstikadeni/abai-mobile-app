package com.dicoding.abai.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dicoding.abai.R
import com.dicoding.abai.databinding.ActivityQuizResultBinding

class QuizResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarResultQuiz)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        val correctAnswersCount = intent.getIntExtra("correctAnswersCount", 0)

        val congratsImageResId = when (correctAnswersCount) {
            3 -> R.drawable.correct_three
            2 -> R.drawable.correct_two
            1 -> R.drawable.correct_one
            else -> R.drawable.all_false
        }

        val congratsText = when (correctAnswersCount) {
            3 -> "Selamat! Anda menjawab semua pertanyaan dengan benar!"
            2 -> "Kerja bagus! Anda menjawab dua pertanyaan dengan benar!"
            1 -> "Bagus! Anda menjawab satu pertanyaan dengan benar!"
            else -> "Coba lagi! Anda belum menjawab pertanyaan dengan benar."
        }

        binding.congratsImage.setImageResource(congratsImageResId)
        binding.congratsText.text = congratsText

        binding.btnBackToDashboard.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}




