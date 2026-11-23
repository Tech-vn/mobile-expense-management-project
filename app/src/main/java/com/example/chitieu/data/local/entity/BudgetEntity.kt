package com.example.chitieu.data.local.entity

data class BudgetEntity(
    val id: String,
    val categoryId: String?, // null = ngân sách tổng của tháng
    val limitAmount: Double,
    val monthYear: String // ví dụ "11/2026"
)
