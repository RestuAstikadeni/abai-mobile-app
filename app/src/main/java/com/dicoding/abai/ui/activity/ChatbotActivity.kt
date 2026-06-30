package com.dicoding.abai.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.abai.adapter.ChatbotAdapter
import com.dicoding.abai.databinding.ActivityChatbotBinding
import com.dicoding.abai.helper.ConstantsObject
import com.dicoding.abai.response.Message
import com.dicoding.abai.viewmodel.ChatbotViewModel
import com.google.firebase.auth.FirebaseAuth

class ChatbotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatbotBinding
    private lateinit var chatbotAdapter: ChatbotAdapter
    private val chatbotViewModel: ChatbotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSendMessageButton()
        observeChatbotResponse()

        val intentData = intent.getStringExtra(ConstantsObject.LOGIN_TO_CHATBOT)
        if (intentData != null) {
            val message = ""
            val firstSession = true
            chatbotViewModel.sendMessage(message, firstSession)
        }

        binding.backButton.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finish()
        }

    }

    private fun setupRecyclerView() {
        chatbotAdapter = ChatbotAdapter(mutableListOf()) // Initialize with empty mutable list
        binding.rvChatbot.apply {
            layoutManager = LinearLayoutManager(this@ChatbotActivity)
            adapter = chatbotAdapter
        }
    }

    private fun setupSendMessageButton() {
        binding.sendMessageButton.setOnClickListener {
            val messageText = binding.messageEditText.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }
    }

    private fun sendMessage(messageText: String) {
        val message = Message(messageText, true) // Create a sender message
        chatbotAdapter.addMessage(message)
        val firstSession = false
        chatbotViewModel.sendMessage(message.text, firstSession)
        Log.d("CHATBOT", "sendMessage: ${message.text} , ${firstSession}")
        binding.messageEditText.setText("")
        scrollToBottom()
    }

    private fun observeChatbotResponse() {
        chatbotViewModel.chatbotResponse.observe(this) { response ->
            response.getContentIfNotHandled()?.let { botResponse ->
                val message = Message(botResponse, false) // Create a receiver message
                chatbotAdapter.addMessage(message)
                scrollToBottom()
            }
        }

        chatbotViewModel.errorMessage.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                // Handle error message display here
            }
        }
    }

    private fun scrollToBottom() {
        binding.rvChatbot.scrollToPosition(chatbotAdapter.itemCount - 1)
    }
}