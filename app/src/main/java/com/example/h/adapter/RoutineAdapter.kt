package com.example.h.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.h.data.RoutineItem
import com.example.h.databinding.ItemRoutineBinding

class RoutineAdapter(
    private val onRoutineClick: (RoutineItem) -> Unit,
    private val onRoutineLongClick: (RoutineItem) -> Unit
) : ListAdapter<RoutineItem, RoutineAdapter.RoutineViewHolder>(RoutineDiffCallback) {

    class RoutineViewHolder(private val binding: ItemRoutineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RoutineItem) {
            binding.tvRoutineName.text = item.name
            // Glide 등을 사용하여 GIF 이미지 로딩
            // Glide.with(binding.root.context).load(item.gifUrl).into(binding.ivRoutine)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoutineViewHolder {
        val binding = ItemRoutineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RoutineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoutineViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener {
            onRoutineClick(item)
        }
        holder.itemView.setOnLongClickListener {
            onRoutineLongClick(item)
            true // 롱클릭 이벤트 소비
        }
    }
}

object RoutineDiffCallback : DiffUtil.ItemCallback<RoutineItem>() {
    override fun areItemsTheSame(oldItem: RoutineItem, newItem: RoutineItem): Boolean {
        return oldItem.name == newItem.name // 고유 ID가 있다면 그것으로 비교하는 것이 더 정확
    }
    override fun areContentsTheSame(oldItem: RoutineItem, newItem: RoutineItem): Boolean {
        return oldItem == newItem
    }
}