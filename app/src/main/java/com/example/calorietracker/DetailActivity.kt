package com.example.calorietracker

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.calorietracker.databinding.ActivityDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val TAG = "FoodDetailActivity"
const val FOOD_EXTRA = "FOOD_EXTRA"

class DetailActivity : AppCompatActivity() {

    private lateinit var inputFoodNameTv: EditText
    private lateinit var inputFoodCaloriesTv: EditText
    private lateinit var submitButton: Button
    private lateinit var binding: ActivityDetailBinding

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        inputFoodNameTv = findViewById(R.id.inputFoodNameTv)
        inputFoodCaloriesTv = findViewById(R.id.inputFoodCaloriesTv)
        submitButton = findViewById(R.id.submitButton)

        db = AppDatabase.getInstance(this)

        val calendar = findViewById<CalendarView>(R.id.calendarView)
        val selector = findViewById<LinearLayout>(R.id.dateSelector)
        val dateText = findViewById<TextView>(R.id.dateText)


        calendar.visibility = View.GONE
        val today = java.util.Calendar.getInstance()
        val month = today.get(java.util.Calendar.MONTH) + 1
        val day = today.get(java.util.Calendar.DAY_OF_MONTH)
        val year = today.get(java.util.Calendar.YEAR)

        calendar.maxDate = today.timeInMillis
        var selectedDate:String = "%04d-%02d-%02d".format(year, month, day)
        dateText.text = "$month/$day/$year"

        selector.setOnClickListener {
            calendar.visibility =
                if (calendar.visibility == View.GONE) View.VISIBLE else View.GONE
        }


        calendar.setOnDateChangeListener { _, year, month, day ->
            selectedDate = "%04d-%02d-%02d".format(year, month + 1, day)
            dateText.text = "${month + 1}/$day/$year"
            calendar.visibility = View.GONE
        }

        submitButton.setOnClickListener {
            val foodName = inputFoodNameTv.text.toString().trim()
            val caloriesText = inputFoodCaloriesTv.text.toString().trim()
            val dateT = dateText.text.toString().trim()
            // Validate input
            if (foodName.isEmpty() || caloriesText.isEmpty()) {
                Toast.makeText(this, "Please enter both name and calories", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                db.foodDao().insert(FoodEntity(name = foodName, calories = caloriesText, date = dateT))

                launch(Dispatchers.Main) {
                    Toast.makeText(this@DetailActivity, "Food added!", Toast.LENGTH_SHORT).show()
                }
            }

            val intent = android.content.Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }


}
