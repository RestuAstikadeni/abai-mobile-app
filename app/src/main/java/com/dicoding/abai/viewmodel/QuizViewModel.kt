package com.dicoding.abai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dicoding.abai.Event
import com.dicoding.abai.response.DataItem
import com.dicoding.abai.response.DataItemQuiz
import com.dicoding.abai.response.QuizResponse
import com.dicoding.abai.retrofit.ApiConfig
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class QuizViewModel : ViewModel() {

    private val _quizData = MutableLiveData<QuizResponse>()
    val quizData: LiveData<QuizResponse> get() = _quizData

    private val _errorMessage = MutableLiveData<Event<String>>()
    val errorMessage: LiveData<Event<String>> = _errorMessage

    fun getQuizData(storyId: Int) {
        ApiConfig.getApiServiceForQuiz().getQuizData(storyId).enqueue(object : Callback<QuizResponse> {
            override fun onResponse(call: Call<QuizResponse>, response: Response<QuizResponse>) {
                if (response.isSuccessful) {
                    _quizData.value = response.body()
                } else {
                    _errorMessage.value = Event("Failed to fetch quiz data: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<QuizResponse>, t: Throwable) {
                _errorMessage.value = Event("Error: ${t.message}")
            }
        })
    }

}