package com.example.prmp_labs.domain

data class CalculationResult(
    val result: String,
    val historyItem: HistoryItem? = null
)