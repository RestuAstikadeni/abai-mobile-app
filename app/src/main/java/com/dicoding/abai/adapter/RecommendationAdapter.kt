package com.dicoding.abai.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dicoding.abai.R
import com.dicoding.abai.databinding.ItemRvBinding
import com.dicoding.abai.response.RecommendationResponseItem

class RecommendationAdapter : RecyclerView.Adapter<RecommendationAdapter.ViewHolder>() {

    private var recommendationList = listOf<RecommendationResponseItem?>()

    fun submitList(list: List<RecommendationResponseItem?>) {
        recommendationList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRvBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recommendation = recommendationList[position]
        holder.bind(recommendation)
    }

    override fun getItemCount(): Int = recommendationList.size

    inner class ViewHolder(private val binding: ItemRvBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bindItem: RecommendationResponseItem?) {
            binding.apply {
                if (bindItem != null) {
                    tvItemTitleName.text = bindItem.title
                }
                if (bindItem != null) {
                    tvItemDescription.text = bindItem.overview
                }
                if (bindItem != null) {
                    Glide.with(itemView)
                        .load(bindItem.thumbnail)
                        .placeholder(R.drawable.ic_baseline_broken_image_24)
                        .error(R.drawable.ic_baseline_broken_image_24)
                        .into(imgCoverStory)
                }
            }
        }
    }
}