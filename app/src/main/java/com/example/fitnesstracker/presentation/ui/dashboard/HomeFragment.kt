package com.example.fitnesstracker.presentation.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitnesstracker.R
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.core.SessionManager
import com.example.fitnesstracker.data.api.RetrofitClient
import com.example.fitnesstracker.data.repository.WorkoutRepositoryImpl
import com.example.fitnesstracker.databinding.FragmentHomeBinding
import com.example.fitnesstracker.presentation.ui.tracking.ActiveWorkoutActivity

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var viewModel: DashboardViewModel
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: WorkoutAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentHomeBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        setupViewModel()
        setupListeners()

        val userId = sessionManager.getUserId()
        if (userId != -1) {
            binding.tvGreeting.text = "Good Morning,\n${sessionManager.getUserName()}"
            viewModel.getHistory(userId)
        }
    }

    private fun setupRecyclerView() {
        adapter = WorkoutAdapter(emptyList())
        binding.rvRecent.layoutManager = LinearLayoutManager(context)
        binding.rvRecent.adapter = adapter
    }

    private fun setupViewModel() {
        val factory = DashboardViewModelFactory(WorkoutRepositoryImpl(RetrofitClient.instance))
        viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        viewModel.workoutHistory.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> { /* Show loading if needed */ }
                is Resource.Success -> {
                    val list = resource.data ?: emptyList()
                    adapter.updateList(list)
                }
                is Resource.Error -> {
                    Toast.makeText(context, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupListeners() {
        binding.fabStartWorkout.setOnClickListener {
            val intent = Intent(requireContext(), ActiveWorkoutActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val userId = sessionManager.getUserId()
        if(userId != -1) viewModel.getHistory(userId)
    }
}