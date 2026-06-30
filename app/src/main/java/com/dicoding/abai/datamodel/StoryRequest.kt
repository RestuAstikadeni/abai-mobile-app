package com.dicoding.abai.datamodel

import com.google.gson.annotations.SerializedName

data class StoryRequest (
    @SerializedName("story_id") val storyId: Int,
    @SerializedName("top_n") val topN: Int
)


data class Story(
    val id: Int,
    val overview: String,
    val author: String,
    val origin: String,
    val genre: String
)