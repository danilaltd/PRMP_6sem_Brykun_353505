package com.example.prmp_labs.domain

data class HistoryItem(
    val expression: String = "",
    val result: String = "",
    val timestamp: Long = System.currentTimeMillis()
)