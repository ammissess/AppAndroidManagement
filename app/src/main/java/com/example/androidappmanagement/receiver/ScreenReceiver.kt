package com.example.androidappmanagement.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ScreenReceiver(
    private val onLog: (String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                onLog("Màn hình đã bật")
            }
            Intent.ACTION_SCREEN_OFF -> {
                onLog("Màn hình đã tắt")
            }
        }
    }
}
