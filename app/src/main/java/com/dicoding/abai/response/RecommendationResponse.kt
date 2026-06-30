package com.dicoding.abai.response

import com.google.gson.annotations.SerializedName

data class RecommendationResponse(

    @field:SerializedName("RecommendationResponse")
    val recommendationResponse: List<RecommendationResponseItem?>? = null
)

data class RecommendationResponseItem(

    @field:SerializedName("overview")
    val overview: String? = null,

    @field:SerializedName("thumbnail")
    val thumbnail: Any? = null,

    @field:SerializedName("updated_at")
    val updatedAt: Long? = null,

    @field:SerializedName("author")
    val author: String? = null,

    @field:SerializedName("origin")
    val origin: String? = null,

    @field:SerializedName("genre")
    val genre: String? = null,

    @field:SerializedName("created_at")
    val createdAt: Long? = null,

    @field:SerializedName("combined_text")
    val combinedText: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("title")
    val title: String? = null
)
