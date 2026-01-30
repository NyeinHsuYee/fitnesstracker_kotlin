package com.example.fitnesstracker.presentation.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fitnesstracker.databinding.ItemWorkoutBinding
import com.example.fitnesstracker.domain.model.WorkoutEntry

class WorkoutAdapter(private var workouts: List<WorkoutEntry>) : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>() {

    inner class WorkoutViewHolder(val binding: ItemWorkoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val binding = ItemWorkoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkoutViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        val workout = workouts[position]
        with(holder.binding) {
            tvWorkoutName.text = workout.workoutName
            tvDuration.text = "${workout.durationMin} mins"
            tvCalories.text = "${workout.calories} kcal"
            tvDate.text = workout.date
            tvDetails.text = if (workout.distanceKm != null) "${workout.distanceKm} km" else ""
        }
    }

    override fun getItemCount() = workouts.size

    fun updateList(newList: List<WorkoutEntry>) {
        workouts = newList
        notifyDataSetChanged()
    }
}