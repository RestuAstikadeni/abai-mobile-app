package com.dicoding.abai.response

import com.google.gson.annotations.SerializedName


data class ChatbotResponse(

    @field:SerializedName("response")
    val response: String? = null
)

data class Message(
    val text: String,
    val isSender: Boolean // true if message is from sender, false if from receiver
)
data class MessageChatbot(
    val text: String,
    val firstSession: Boolean
)