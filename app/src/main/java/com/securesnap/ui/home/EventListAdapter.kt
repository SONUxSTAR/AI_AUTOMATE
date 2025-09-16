package com.securesnap.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.securesnap.data.models.CaptureEvent
import com.securesnap.databinding.ItemEventBinding
import java.text.SimpleDateFormat
import java.util.Locale

class EventListAdapter(
    private val onClick: (CaptureEvent) -> Unit
) : ListAdapter<CaptureEvent, EventListAdapter.EventViewHolder>(EventDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = getItem(position)
        holder.bind(event)
        holder.itemView.setOnClickListener { onClick(event) }
    }

    class EventViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: CaptureEvent) {
            binding.eventTimestamp.text = "Intruder Alert"
            binding.eventDate.text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(event.timestamp)
        }
    }
}

object EventDiffCallback : DiffUtil.ItemCallback<CaptureEvent>() {
    override fun areItemsTheSame(oldItem: CaptureEvent, newItem: CaptureEvent): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: CaptureEvent, newItem: CaptureEvent): Boolean {
        return oldItem == newItem
    }
}
