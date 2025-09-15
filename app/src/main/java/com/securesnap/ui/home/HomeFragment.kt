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

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.securesnap.R
import com.securesnap.SecureSnapApp
import com.securesnap.databinding.FragmentHomeBinding
import com.securesnap.ui.EventDetailActivity
import com.securesnap.ui.ViewModelFactory
import com.securesnap.util.DeviceAdminManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels {
        ViewModelFactory((requireActivity().application as SecureSnapApp).repository)
    }

    private lateinit var eventListAdapter: EventListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun setupRecyclerView() {
        eventListAdapter = EventListAdapter { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java).apply {
                putExtra(EventDetailActivity.EXTRA_EVENT_ID, event.id)
            }
            startActivity(intent)
        }
        binding.eventsRecyclerView.apply {
            adapter = eventListAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.events.collectLatest { events ->
                binding.emptyView.isVisible = events.isEmpty()
                binding.eventsRecyclerView.isVisible = events.isNotEmpty()
                eventListAdapter.submitList(events)
            }
        }
    }

    private fun updateServiceStatus() {
        val isActive = DeviceAdminManager.isDeviceAdminActive(requireContext())
        if (isActive) {
            binding.statusValue.text = getString(R.string.service_enabled)
            binding.statusValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_success))
        } else {
            binding.statusValue.text = getString(R.string.service_disabled)
            binding.statusValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_error))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
