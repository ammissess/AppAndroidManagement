package com.example.androidappmanagement.model

data class LogItem(
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
