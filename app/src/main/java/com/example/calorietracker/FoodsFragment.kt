package com.example.calorietracker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.calorietracker.databinding.ActivityMainBinding
import com.example.calorietracker.databinding.FragmentFoodsBinding
import kotlinx.coroutines.launch



// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [FoodsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */

private const val TAG = "FoodsFragment"
class FoodsFragment : Fragment() {

    private var _binding: FragmentFoodsBinding? = null
    private val binding get() = _binding!!

    private val foods = mutableListOf<Food>()
    private lateinit var foodAdapter: FoodAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFoodsBinding.inflate(inflater, container, false)

        // RecyclerView setup
        foodAdapter = FoodAdapter(foods) { food ->
            Toast.makeText(requireContext(), "Clicked ${food.name}", Toast.LENGTH_SHORT).show()
        }

        binding.foodsRecyclerView.apply {
            adapter = foodAdapter
            layoutManager = LinearLayoutManager(requireContext())
            addItemDecoration(DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL))
        }

        // Add button
        binding.addButton.setOnClickListener {
            startActivity(Intent(requireContext(), DetailActivity::class.java))
        }

        fetchFoods()

        return binding.root
    }

    private fun fetchFoods() {
        lifecycleScope.launch {
            val db = (requireActivity().application as FoodApplication).db
            db.foodDao().getAll().collect { databaseList ->
                val mappedList = databaseList.map { entity ->
                    Food(entity.name, entity.calories, entity.date)
                }
                foods.clear()
                foods.addAll(mappedList)
                foodAdapter.notifyDataSetChanged()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): FoodsFragment = FoodsFragment()
    }
}