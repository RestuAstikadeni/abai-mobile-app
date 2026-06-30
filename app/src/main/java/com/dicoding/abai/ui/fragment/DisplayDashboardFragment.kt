package com.dicoding.abai.ui.fragment

import android.os.Bundle
import android.text.style.TtsSpan.ARG_USERNAME
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import com.dicoding.abai.adapter.RecommendationAdapter
import com.dicoding.abai.adapter.StoryAdapter
import com.dicoding.abai.databinding.FragmentDisplayDashboardBinding
import com.dicoding.abai.response.DataItem
import com.dicoding.abai.response.RecommendationResponseItem
import com.dicoding.abai.viewmodel.DashboardViewModel
import com.dicoding.abai.viewmodel.ReadingViewModel
import com.dicoding.abai.viewmodel.ViewModelFactory


class DisplayDashboardFragment : Fragment() {

    private lateinit var binding: FragmentDisplayDashboardBinding
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var readingViewModel: ReadingViewModel

    private val recommendationAdapter: RecommendationAdapter by lazy { RecommendationAdapter() }
    private val adapter: StoryAdapter by lazy { StoryAdapter() }

    private var position: Int = 0
    private var username: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDisplayDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val layoutManager = GridLayoutManager(requireActivity(), 2)
        binding.rvFragmentDisplay.layoutManager = layoutManager

        dashboardViewModel = ViewModelProvider(this, ViewModelFactory.getInstance(requireContext())).get(DashboardViewModel::class.java)
        readingViewModel = ViewModelProvider(this, ViewModelFactory.getInstance(requireContext())).get(ReadingViewModel::class.java)

        binding.rvFragmentDisplay.adapter = adapter

        dashboardViewModel.isLoading.observe(viewLifecycleOwner) { isLoading: Boolean ->
            showLoading(isLoading)
        }

        arguments?.let {
            position = it.getInt(ARG_POSITION)
            username = it.getString(ARG_USERNAME, username)
        }


        when (position) {
            2 -> {
                binding.rvFragmentDisplay.adapter = recommendationAdapter

                readingViewModel.getSession().observe(viewLifecycleOwner) { session ->
                    val userName = session.username
                    readingViewModel.getUserIdByUsername(userName)
                }

                readingViewModel.userId.observe(viewLifecycleOwner) { userId ->
                    if (userId != null) {
                        readingViewModel.getUserHistoryByUserId(userId)
                    } else {
                        showEmptyListMessage()
                    }
                }

                readingViewModel.userHistory.observe(viewLifecycleOwner) { userHistory ->
                    val readStoryIds = userHistory.map { it.storyId }
                    if (readStoryIds.isNotEmpty()) {
                        val topN = 5
                        dashboardViewModel.fetchRecommendationsByReadStoryIds(readStoryIds, topN)
                    } else {
                        showEmptyListMessage()
                    }
                }

                dashboardViewModel.recommendations.observe(viewLifecycleOwner) { recommendationList ->
                    setRecommendationsData(recommendationList)
                }
            }
            3 -> {
                binding.rvFragmentDisplay.adapter = adapter

                readingViewModel.getSession().observe(viewLifecycleOwner) { session ->
                    val userName = session.username
                    readingViewModel.getUserIdByUsername(userName)
                }

                readingViewModel.userId.observe(viewLifecycleOwner) { userId ->
                    readingViewModel.getUserHistoryByUserId(userId)
                }

                readingViewModel.userHistory.observe(viewLifecycleOwner) { userHistory ->
                    if (userHistory.isNullOrEmpty()) {
                        showEmptyListMessage()
                    } else {
                        val sortedUserHistory = userHistory.sortedByDescending { it.id }
                        val readStoryIds = sortedUserHistory.map { it.storyId }

                        dashboardViewModel.stories.observe(viewLifecycleOwner) { stories ->
                            val readStories = readStoryIds.mapNotNull { storyId ->
                                stories?.find { it?.id == storyId }
                            }
                            if (readStories.isEmpty()) {
                                showEmptyListMessage()
                            } else {
                                setStoriesData(readStories)
                            }
                        }
                    }
                }
            }

            else -> {
                dashboardViewModel.stories.observe(viewLifecycleOwner) { userList ->
                    setStoriesData(userList)}
            }
        }
    }

    private fun setRecommendationsData(recommendationList: List<RecommendationResponseItem?>?) {
        if (recommendationList.isNullOrEmpty()) {
            showEmptyListMessage()
        } else {
            recommendationAdapter.submitList(recommendationList)
            binding.rvFragmentDisplay.visibility = View.VISIBLE
            binding.textUsername.visibility = View.GONE
        }
    }


    fun setStoriesData(storiesList: List<DataItem?>?) {
        if (storiesList.isNullOrEmpty()) {
            showEmptyListMessage()
        } else {
            adapter.submitList(storiesList)
            binding.rvFragmentDisplay.visibility = View.VISIBLE
            binding.textUsername.visibility = View.GONE
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showEmptyListMessage() {
        binding.rvFragmentDisplay.visibility = View.GONE
        binding.textUsername.visibility = View.VISIBLE
        binding.textUsername.text = "Anda Belum Membaca Cerita"
    }

    companion object {
        const val ARG_POSITION = "position"
        const val ARG_USERNAME = "username"
    }
}