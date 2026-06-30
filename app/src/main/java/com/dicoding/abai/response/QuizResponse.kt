package com.dicoding.abai.response

import com.google.gson.annotations.SerializedName

data class QuizResponse(

    @field:SerializedName("code")
    val code: Int? = null,

    @field:SerializedName("data")
    val data: List<DataItemQuiz?>? = null,

    @field:SerializedName("message")
    val message: String? = null,

    @field:SerializedName("status")
    val status: String? = null
)

data class ChoicesItem(

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("option")
    val option: String? = null
)

data class DataItemQuiz(

    @field:SerializedName("question")
    val question: String? = null,

    @field:SerializedName("answer")
    val answer: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("choices")
    val choices: List<ChoicesItem?>? = null
)
