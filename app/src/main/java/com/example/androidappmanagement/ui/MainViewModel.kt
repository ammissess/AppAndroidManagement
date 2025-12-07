package com.example.androidappmanagement.ui

import androidx.lifecycle.ViewModel
import com.example.androidappmanagement.model.LogItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {

    private val _logs = MutableStateFlow<List<LogItem>>(emptyList())
    val logs: StateFlow<List<LogItem>> = _logs.asStateFlow()

    fun addLog(message: String) {
        val newItem = LogItem(message = message)
        // Thêm log mới lên đầu danh sách
        _logs.update { current ->
            listOf(newItem) + current
        }
    }
}
