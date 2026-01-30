package com.example.fitnesstracker.presentation.ui.analytics

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fitnesstracker.R
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.RetrofitClient
import com.example.fitnesstracker.data.repository.StatsRepositoryImpl
import com.example.fitnesstracker.databinding.FragmentAnalyticsBinding
import com.example.fitnesstracker.domain.model.DailyStat
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class AnalyticsFragment : Fragment(R.layout.fragment_analytics) {

    private lateinit var binding: FragmentAnalyticsBinding
    private lateinit var viewModel: AnalyticsViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentAnalyticsBinding.bind(view)

        // Manual Injection
        val api = RetrofitClient.instance
        val repo = StatsRepositoryImpl(api)
        val factory = AnalyticsViewModelFactory(repo)

        viewModel = ViewModelProvider(this, factory)[AnalyticsViewModel::class.java]

        setupChartStyle()

        viewModel.weeklyStats.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> { }
                is Resource.Success -> {
                    updateChart(resource.data ?: emptyList())
                }
                is Resource.Error -> {
                    Toast.makeText(context, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.totalCalories.observe(viewLifecycleOwner) { total ->
            binding.tvTotalCalories.text = "$total kcal"
        }

        viewModel.loadStats(userId = 1)
    }

    private fun setupChartStyle() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisLeft.setDrawGridLines(true)
            axisRight.isEnabled = false
        }
    }

    private fun updateChart(stats: List<DailyStat>) {
        if (stats.isEmpty()) return
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        stats.forEachIndexed { index, stat ->
            entries.add(BarEntry(index.toFloat(), stat.totalCalories))
            labels.add(if(stat.date.length >= 5) stat.date.takeLast(5) else stat.date)
        }

        val dataSet = BarDataSet(entries, "Calories")
        dataSet.color = Color.BLUE
        val data = BarData(dataSet)
        binding.barChart.data = data
        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.barChart.invalidate()
    }
}