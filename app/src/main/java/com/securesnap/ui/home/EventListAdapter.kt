// Copyright 2024 Jules
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS-IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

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
    private val onItemClicked: (CaptureEvent) -> Unit
) : ListAdapter<CaptureEvent, EventListAdapter.EventViewHolder>(EventDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = getItem(position)
        holder.bind(event)
        holder.itemView.setOnClickListener {
            onItemClicked(event)
        }
    }

    class EventViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dateFormat = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())

        fun bind(event: CaptureEvent) {
            binding.eventDate.text = dateFormat.format(event.timestamp)
            if (event.latitude != null && event.longitude != null) {
                binding.eventLocation.text = "Lat: ${event.latitude}, Lon: ${event.longitude}"
            } else {
                binding.eventLocation.text = "Location not available"
            }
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
