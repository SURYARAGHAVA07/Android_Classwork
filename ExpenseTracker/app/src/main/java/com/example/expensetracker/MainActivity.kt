package com.example.expensetracker

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import java.io.File

class MainActivity : AppCompatActivity() {
    private val expenses = mutableListOf<Expense>()
    private lateinit var adapter: ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val titleInput = findViewById<EditText>(R.id.titleInput)
        val amountInput = findViewById<EditText>(R.id.amountInput)
        val dateTimePicker = findViewById<Button>(R.id.dateTimePicker)
        val addExpenseButton = findViewById<Button>(R.id.addExpenseButton)
        val exportCSVButton = findViewById<Button>(R.id.exportCSVButton)
        val expenseRecyclerView = findViewById<RecyclerView>(R.id.expenseRecyclerView)

        dateTimePicker.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker().build()
            datePicker.show(supportFragmentManager, "DATE_PICKER")
            datePicker.addOnPositiveButtonClickListener {
                dateTimePicker.text = datePicker.headerText
            }
        }

        adapter = ExpenseAdapter(expenses)
        expenseRecyclerView.layoutManager = LinearLayoutManager(this)
        expenseRecyclerView.adapter = adapter

        addExpenseButton.setOnClickListener {
            val title = titleInput.text.toString()
            val amount = amountInput.text.toString().toDoubleOrNull() ?: 0.0
            val dateTime = dateTimePicker.text.toString()

            if (title.isNotEmpty() && amount > 0) {
                expenses.add(Expense(expenses.size, title, amount, "General", dateTime))
                adapter.notifyDataSetChanged()
                titleInput.text.clear()
                amountInput.text.clear()
                Snackbar.make(it, "Expense Added", Snackbar.LENGTH_SHORT).show()
            }
        }

        exportCSVButton.setOnClickListener { exportToCSV() }
    }

    private fun exportToCSV() {
        val fileName = "QuickExpense_${System.currentTimeMillis()}.csv"
        val file = File(filesDir, fileName) // Internal storage path

        file.bufferedWriter().use { out ->
            out.write("ID,Title,Amount,Category,Date\n")
            for (expense in expenses) {
                out.write("${expense.id},${expense.title},${expense.amount},${expense.category},${expense.dateTime}\n")
            }
        }

        Toast.makeText(this, "Saved to internal storage as $fileName", Toast.LENGTH_LONG).show()
    }

}
