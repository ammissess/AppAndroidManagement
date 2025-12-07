package com.example.androidappmanagement.repository

import com.example.androidappmanagement.data.LogDao
import com.example.androidappmanagement.data.LogEntry

class LogRepository(private val dao: LogDao) {

    fun getLogs() = dao.getAllLogs()

    suspend fun addLog(msg: String) {
        dao.insert(
            LogEntry(
                message = msg,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
