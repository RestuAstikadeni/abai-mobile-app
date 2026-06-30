package com.dicoding.abai.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicoding.abai.Event
import com.dicoding.abai.helper.ChatbotRequest
import com.dicoding.abai.response.ChatbotResponse
import com.dicoding.abai.response.Message
import com.dicoding.abai.retrofit.ApiConfig
import com.dicoding.abai.retrofit.ApiService
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatbotViewModel : ViewModel() {

    private val _chatbotResponse = MutableLiveData<Event<String>>()
    val chatbotResponse: LiveData<Event<String>> = _chatbotResponse

    private val _errorMessage = MutableLiveData<Event<String>>()
    val errorMessage: LiveData<Event<String>> = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isChatBotError: MutableLiveData<Throwable?> = MutableLiveData()
    val isChatBotError: LiveData<Throwable?> = _isChatBotError



    private val chatbotAPI: ApiService = ApiConfig.getApiServiceForChatbot()

    fun sendMessage(message: String, firstSession: Boolean) {
        _isLoading.value = true
        val requestBody =   ChatbotRequest(message, firstSession)
        Log.d("CHATBOT VIEWMODEL", "sendMessage: ${message}, ${firstSession} ")

        viewModelScope.launch {
            try {
                val response = ApiConfig.getApiServiceForChatbot().getResponse(requestBody)
                response.enqueue( object : Callback<ChatbotResponse> {
                    override fun onResponse(call: Call<ChatbotResponse>, response: Response<ChatbotResponse>) {
                        _isLoading.value = false
                        if (response.isSuccessful) {
                            val chatbotResponse = response.body()
                            chatbotResponse?.let {
                                _chatbotResponse.value = Event("${chatbotResponse.response}")
                                Log.d("CHATBOT VIEWMODEL", "response chatbot: ${chatbotResponse.response} ")
                            }
                        } else {
                            Log.d("CHATBOT", "onResponse: isFailure ")
                            _errorMessage.value = Event("Failed to get bot response: ${response.message()}")

                        }
                    }
                    override fun onFailure(call: Call<ChatbotResponse>, t: Throwable) {
                        Log.d("CHATBOT", "onResponse: isFailure ")
                    }
                })
            } catch (t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = Event("Error: ${t.message}")
            }
        }
    }
}