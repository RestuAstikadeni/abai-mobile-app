package com.dicoding.abai.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.dicoding.abai.Event
import com.dicoding.abai.database.UserRepository
import com.dicoding.abai.datamodel.StoryRequest
import com.dicoding.abai.helper.UserModel
import com.dicoding.abai.helper.UserPreference
import com.dicoding.abai.response.DataItem
import com.dicoding.abai.response.RecommendationResponseItem
import com.dicoding.abai.response.StoriesResponse
import com.dicoding.abai.retrofit.ApiConfig
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardViewModel (
    private val repository: UserRepository,
    private val userPreference: UserPreference
) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading


    private val _errorMessage = MutableLiveData<Event<String>>()
    val errorMessage: LiveData<Event<String>> = _errorMessage

    private val _stories = MutableLiveData<List<DataItem?>?>()
    val stories: MutableLiveData<List<DataItem?>?> = _stories

    private val _userId = MutableLiveData<Int?>()
    val userId: MutableLiveData<Int?> = _userId

    private val _userMissionCompleted = MutableLiveData<Int>()
    val userMissionCompleted: LiveData<Int> = _userMissionCompleted

    private val _recommendations = MutableLiveData<List<RecommendationResponseItem?>>()
    val recommendations: LiveData<List<RecommendationResponseItem?>> = _recommendations

    private val _searchResults = MutableLiveData<List<DataItem?>?>()
    val searchResults: LiveData<List<DataItem?>?> = _searchResults

    init {
        storiesViewer()
    }

    fun getSession(): LiveData<UserModel> {
        return repository.getSession().asLiveData()
    }

    fun getUserIdByUsername(username: String) {
        viewModelScope.launch {
            val userId = repository.getUserIdByUsername(username)
            _userId.postValue(userId)
        }
    }


    fun getUserMissionCompleted(userId : Int) {
        viewModelScope.launch {
            val missionCompleted = repository.getUserMissionCompleted( userId)
            _userMissionCompleted.postValue(missionCompleted)
        }
    }

    fun searchStoriesByTitle(title: String) {
        _isLoading.value = true
        val client = ApiConfig.getApiServiceForUser().getSearch(title)
        client.enqueue(object : Callback<StoriesResponse> {
            override fun onResponse(call: Call<StoriesResponse>, response: Response<StoriesResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _searchResults.value = response.body()?.data
                    Log.d("DashboardViewModel", "Search successful: ${response.body()?.data}")
                } else {
                    _errorMessage.value = Event("Failed to search stories: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<StoriesResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = Event("Error: ${t.message}")
            }
        })
    }


    private fun storiesViewer() {
        _isLoading.value = true
        val client = ApiConfig.getApiServiceForUser().getStories()
        client.enqueue(object : Callback<StoriesResponse> {
            override fun onResponse(call: Call<StoriesResponse>, response: Response<StoriesResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _stories.value = response.body()?.data
                    Log.d("DASHBOARD", "onResponse: ${response.body()?.message} ")

                } else {
                    _errorMessage.value = Event("Failed to fetch users: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<StoriesResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = Event("Error: ${t.message}")
            }
        })
    }

    fun fetchRecommendationsByReadStoryIds(readStoryIds: List<Int>, topN: Int) {
        Log.d("DashboardViewModel", "fetchRecommendationsByReadStoryIds: readStoryIds=$readStoryIds, topN=$topN")
        if (readStoryIds.isNotEmpty()) {
            val storyId = readStoryIds.last() // Menggunakan storyId terakhir dari yang telah dibaca
            fetchRecommendations(storyId, topN)
        } else {
            _errorMessage.value = Event("Failed to fetch recommendations: No read storyIds available")
        }
    }

    fun fetchRecommendations(storyId: Int, topN: Int) {
        val storyRequest = StoryRequest(storyId, topN)
        val apiService = ApiConfig.getApiServiceForRecommendation(storyRequest)
        val client = apiService.getRecommendations(storyRequest)

        _isLoading.value = true
        client.enqueue(object : Callback<List<RecommendationResponseItem>> {
            override fun onResponse(call: Call<List<RecommendationResponseItem>>, response: Response<List<RecommendationResponseItem>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _recommendations.postValue(response.body())
                } else {
                    _errorMessage.value = Event("Failed to fetch recommendations: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<List<RecommendationResponseItem>>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = Event("Error: ${t.message}")
            }
        })
    }

}