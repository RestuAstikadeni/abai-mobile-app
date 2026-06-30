package com.dicoding.abai.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.abai.R
import com.dicoding.abai.adapter.StoryAdapter
import com.dicoding.abai.databinding.ActivitySearchResultBinding
import com.dicoding.abai.response.DataItem
import com.dicoding.abai.viewmodel.DashboardViewModel
import com.dicoding.abai.viewmodel.ViewModelFactory

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultBinding
    private val dashboardViewModel by viewModels<DashboardViewModel> {
        ViewModelFactory.getInstance(this)
    }
    private val adapter: StoryAdapter by lazy { StoryAdapter() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding.rvSearchResult.layoutManager = layoutManager
        binding.rvSearchResult.adapter = adapter

        val query = intent.getStringExtra("search_query")
        query?.let {
            binding.textSearchQuery.text = "Hasil Pencarian: $it"
            dashboardViewModel.searchStoriesByTitle(it)
        }

        dashboardViewModel.searchResults.observe(this) { searchResults ->
            if (searchResults.isNullOrEmpty()) {
                showEmptyListMessage()
            } else {
                setStoriesData(searchResults)
            }
        }
    }

    private fun setStoriesData(storiesList: List<DataItem?>?) {
        if (storiesList.isNullOrEmpty()) {
            showEmptyListMessage()
        } else {
            adapter.submitList(storiesList)
        }
    }

    private fun showEmptyListMessage() {
        // Implementasi untuk menampilkan pesan kosong
        Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
    }
}