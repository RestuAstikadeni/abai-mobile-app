package com.dicoding.abai.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.dicoding.abai.R
import com.dicoding.abai.adapter.SectionsPagerAdapter
import com.dicoding.abai.databinding.ActivityDashboardBinding
import com.dicoding.abai.ui.fragment.DisplayDashboardFragment
import com.dicoding.abai.viewmodel.DashboardViewModel
import com.dicoding.abai.viewmodel.ViewModelFactory
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.ktx.auth
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding:ActivityDashboardBinding

    private val dashboardViewModel by viewModels<DashboardViewModel> {
        ViewModelFactory.getInstance(this)
    }

    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private lateinit var mAuth: FirebaseAuth

    private lateinit var levelName: String
    private lateinit var userName: String
    private var displayName: String? = ""
    private var currentUserId = 0
    private var userMissionCompleted: Int = 0

    private var photoUrl: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)


        mAuth = com.google.firebase.ktx.Firebase.auth
        val firebaseUser = mAuth.currentUser

        if (firebaseUser == null) {

        } else {
            photoUrl = firebaseUser.photoUrl
            displayName = firebaseUser.displayName
        }

        val sectionsPagerAdapter = SectionsPagerAdapter(this)
        binding.viewPager.adapter = sectionsPagerAdapter

        binding.fabChatBot.setOnClickListener {
            startActivity(Intent(this@DashboardActivity, ChatbotActivity::class.java))
        }

        dashboardViewModel.getSession().observe(this) {session ->
            if (session.isLogin) {
                Log.d("DASHBOARD ACTIVITY", "isLogin = ${session.isLogin} ")
                binding.textViewUsername.text = displayName
                if (photoUrl != null) {
                    Log.d("DASHBOARD ACTIVITY", "photoUrl = $photoUrl ")
                    Glide.with(binding.imgUserProfile)
                        .load(photoUrl)
                        .into(binding.imgUserProfile)
                } else {
                    Glide.with(binding.imgUserProfile)
                        .load(R.drawable.user_icon)
                        .into(binding.imgUserProfile)
                }
            } else {
                // Not signed in, launch the Login activity
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            }
            userName = session.username
            Log.d("DASHBOARD ACTIVITY", " Session Username $userName")
            dashboardViewModel.getUserIdByUsername(userName)
        }

        dashboardViewModel.userId.observe(this) { userId ->
            // Handle userId yang diperoleh di sini
            Log.d("DASHBOARD ACTIVITY", "UserId diperoleh: $userId")
            if (userId != null) {
                currentUserId = userId
            }

            if (userId != null) {
                dashboardViewModel.getUserMissionCompleted(userId)
            }
        }

        dashboardViewModel.userMissionCompleted.observe(this) {mission ->
            userMissionCompleted = mission
            Log.d("DASHBOARD ACTIVITY", "UserMissionCompleted diperoleh: ${userMissionCompleted} ")
            updateRankUI(mission)
        }

        dashboardViewModel.errorMessage.observe(this) {
            Toast.makeText(
                this@DashboardActivity,
                "username null",
                Toast.LENGTH_SHORT
            ).show()
        }

        with(binding) {
            searchView.setupWithSearchBar(searchBar)
            searchView.editText.setOnEditorActionListener { _, _, _ ->
                searchBar.setText(searchView.text)
                searchView.hide()
                val searchText = searchView.text.toString()
                dashboardViewModel.searchStoriesByTitle(searchText)
                Toast.makeText(this@DashboardActivity, searchText, Toast.LENGTH_SHORT).show()

                // Mengirimkan hasil pencarian ke SearchResultsActivity
                val intent = Intent(this@DashboardActivity, SearchResultsActivity::class.java).apply {
                    putExtra("search_query", searchText)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
                false
            }
        }

        binding.imgUserProfile.setOnClickListener {
            startActivity(Intent(this@DashboardActivity, SettingActivity::class.java))
        }

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Semua"
                1 -> "Rekomendasi"
                2 -> "Histori"
                else -> ""
            }
        }.attach()

    }

    private fun  updateRankUI (missionClaimed: Int) {
        when (missionClaimed) {
            0 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_0)
                binding.imgUserRank.setImageResource(R.drawable.ic_unranked)
            }
            1 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_0)
                binding.imgUserRank.setImageResource(R.drawable.ic_unranked)
            }
            2 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_1)
                binding.imgUserRank.setImageResource(R.drawable.ic_rank_silver)
            }
            3 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_1)
                binding.imgUserRank.setImageResource(R.drawable.ic_rank_silver)
            }
            4 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_2)
                binding.imgUserRank.setImageResource(R.drawable.ic_rank_gold)
            }
            5 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_2)
                binding.imgUserRank.setImageResource(R.drawable.ic_rank_gold)
            }
            6 -> {
                binding.textViewLevelUser.text = getString(R.string.level_name_3)
                binding.imgUserRank.setImageResource(R.drawable.ic_rank_diamond)
            }
        }
    }
}