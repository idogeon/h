package com.example.h.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.h.data.DateItem
import com.example.h.databinding.ItemDateBinding

class DateAdapter(private val onDateClick: (DateItem) -> Unit) :
    ListAdapter<DateItem, DateAdapter.DateViewHolder>(DateDiffCallback) {

    class DateViewHolder(private val binding: ItemDateBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DateItem) {
            binding.tvDay.text = item.day
            binding.tvDate.text = item.date
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val binding = ItemDateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener {
            onDateClick(item)
        }
    }
}

object DateDiffCallback : DiffUtil.ItemCallback<DateItem>() {
    override fun areItemsTheSame(oldItem: DateItem, newItem: DateItem): Boolean {
        return oldItem.fullDate == newItem.fullDate
    }
    override fun areContentsTheSame(oldItem: DateItem, newItem: DateItem): Boolean {
        return oldItem == newItem
    }
}