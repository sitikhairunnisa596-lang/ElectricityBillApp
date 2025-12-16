package com.example.electricitybillapp


data class HistoryModel(
    val id: Int,
    val month: String,
    val unit: Double,
    val totalCost: Double,
    val rebate: Double,
    val finalCost: Double
)
