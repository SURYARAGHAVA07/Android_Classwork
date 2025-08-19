package com.example.expensetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.expensetracker.Expense  // Ensure Expense class is imported


class ExpenseAdapter(private val expenseList: MutableList<Expense>) :
    RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val expenseCard: MaterialCardView = view.findViewById(R.id.expenseCard)
        val expenseTitle: TextView = view.findViewById(R.id.expenseTitle)
        val expenseAmount: TextView = view.findViewById(R.id.expenseAmount)
        val expenseCategory: TextView = view.findViewById(R.id.expenseCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenseList[position]
        holder.expenseTitle.text = expense.title
        holder.expenseAmount.text = "₹${expense.amount}"
        holder.expenseCategory.text = expense.category

        // Click Listener for Editing/Deleting
        holder.expenseCard.setOnClickListener { view ->
            val context = view.context
            MaterialAlertDialogBuilder(context)
                .setTitle("Manage Expense")
                .setMessage("Do you want to edit or delete this expense?")
                .setNegativeButton("Delete") { _, _ ->
                    expenseList.removeAt(position)
                    notifyItemRemoved(position)
                }
                .setPositiveButton("Edit") { _, _ ->
                    // TODO: Open edit dialog (Add later)
                }
                .show()
        }
    }

    override fun getItemCount(): Int = expenseList.size
}
