package com.example.expensetracker

data class Expense(
    val id: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val dateTime: String
)
