package com.dicoding.abai.adapter

import android.os.Message
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dicoding.abai.databinding.ReciverViewBinding
import com.dicoding.abai.databinding.SenderViewBinding

class ChatbotAdapter(private val messages: MutableList<com.dicoding.abai.response.Message>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_RECEIVER = 1
        private const val VIEW_TYPE_SENDER = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_RECEIVER -> {
                val binding = ReciverViewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ReceiverViewHolder(binding)
            }
            VIEW_TYPE_SENDER -> {
                val binding = SenderViewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SenderViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder.itemViewType) {
            VIEW_TYPE_RECEIVER -> {
                val receiverViewHolder = holder as ReceiverViewHolder
                receiverViewHolder.bind(message)
            }
            VIEW_TYPE_SENDER -> {
                val senderViewHolder = holder as SenderViewHolder
                senderViewHolder.bind(message)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isSender) VIEW_TYPE_SENDER else VIEW_TYPE_RECEIVER
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    fun addMessage(message: com.dicoding.abai.response.Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    inner class ReceiverViewHolder(private val binding: ReciverViewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: com.dicoding.abai.response.Message) {
            binding.receiverText.text = message.text
        }
    }

    inner class SenderViewHolder(private val binding: SenderViewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: com.dicoding.abai.response.Message) {
            binding.senderText.text = message.text
        }
    }
}