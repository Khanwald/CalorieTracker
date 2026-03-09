package com.example.calorietracker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.example.calorietracker.databinding.FragmentSummaryBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

private const val TAG = "SummaryFragment"

class SummaryFragment : Fragment() {

    private var _binding: FragmentSummaryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSummaryBinding.inflate(inflater, container, false)

        fetchCalorieSummary()

        return binding.root
    }

    private fun fetchCalorieSummary() {
        lifecycleScope.launch {
            val db = (requireActivity().application as FoodApplication).db
            db.foodDao().getAll().collect { foods ->
                if (foods.isNotEmpty()) {

                    val caloriesByDate: Map<String, Int> = foods
                        .filter { !it.calories.isNullOrBlank() && !it.date.isNullOrBlank() }  // remove null/blank
                        .groupBy { it.date!! }                                               // force non-null date key
                        .mapValues { entry ->
                            entry.value.sumOf { it.calories!!.toIntOrNull() ?: 0 }          // convert string to int safely
                        }

                    val dailyTotals = caloriesByDate.values
                    val avgCaloriesPerDay = if (dailyTotals.isNotEmpty()) dailyTotals.average().toInt() else 0
                    binding.avgCaloriesText.text = "${avgCaloriesPerDay.toString()} cal"

                    val sdf = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
                    val today = sdf.format(Calendar.getInstance().time)

                    val todayCaloriesList = foods
                        .filter { it.date == today }
                        .map { it.calories!!.toIntOrNull() ?: 0 }

                    val maxToday = todayCaloriesList.maxOrNull() ?: 0
                    val minToday = todayCaloriesList.minOrNull() ?: 0

                    binding.maxCaloriesText.text = "${maxToday.toString()} cal"
                    binding.minCaloriesText.text = "${minToday.toString()} cal"


                } else {
                    // Default to 0 if no foods
                    binding.maxCaloriesText.text = "0"
                    binding.minCaloriesText.text = "0"
                    binding.avgCaloriesText.text = "0"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}