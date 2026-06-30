package com.dicoding.abai.retrofit

import com.dicoding.abai.datamodel.StoryRequest
import com.dicoding.abai.helper.ChatbotRequest
import com.dicoding.abai.helper.LoginRequest
import com.dicoding.abai.helper.LoginRequestEmail
import com.dicoding.abai.helper.RegisterRequest
import com.dicoding.abai.response.ChatbotResponse
import com.dicoding.abai.response.LoginResponse
import com.dicoding.abai.response.MissionResponse
import com.dicoding.abai.response.QuizResponse
import com.dicoding.abai.response.RecommendationResponseItem
import com.dicoding.abai.response.RegisterResponse
import com.dicoding.abai.response.StoriesResponse
import com.dicoding.abai.response.StoryDetailsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("stories/search/{title}")
    fun getSearch(
        @Path("title") title: String
    ): Call<StoriesResponse>

    @GET("stories")
    fun getStories()  : Call<StoriesResponse>

    @GET("story-details/{story_id}/{user_id}")
    fun getStoriesData(
        @Path("story_id") storyId : Int?,
        @Path("user_id") userId: Int?
    ): Call<StoryDetailsResponse>

    @GET("missions/{user_id}")
    fun getMissionData(
        @Path("user_id") userId: Int?
    ): Call<MissionResponse>

    @POST("auth/register")
    fun register(@Body request: RegisterRequest): Call<RegisterResponse>

    // Endpoint untuk login berdasarkan email
    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("auth/login-email")
    fun loginEmail(@Body request: LoginRequestEmail): Call<LoginResponse>

    @GET("quizzes/{story_Id}")
    fun getQuizData(@Path("story_Id") storyId: Int): Call<QuizResponse>

    @GET("stories/history/{user_id}")
    fun getHistory(@Path("user_id") userId: Int): Call<StoriesResponse>

    @POST("chatbot")
    fun getResponse(@Body request: ChatbotRequest?): Call<ChatbotResponse>

    @POST("recommend")
    fun getRecommendations(@Body request: StoryRequest): Call<List<RecommendationResponseItem>>
}