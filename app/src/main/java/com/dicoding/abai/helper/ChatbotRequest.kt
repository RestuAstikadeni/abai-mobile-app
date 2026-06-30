package com.dicoding.abai.helper

data class ChatbotRequest (
    val message: String,
    val first_session: Boolean = false
)