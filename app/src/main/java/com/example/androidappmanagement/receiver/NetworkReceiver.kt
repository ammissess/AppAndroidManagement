package com.example.androidappmanagement.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager

class NetworkReceiver(
    private val onLog: (String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetworkInfo

        if (active != null && active.isConnected) {
            val type = when (active.type) {
                ConnectivityManager.TYPE_WIFI -> "WiFi"
                ConnectivityManager.TYPE_MOBILE -> "dữ liệu di động"
                else -> "kết nối khác"
            }
            onLog("Đã kết nối $type")
        } else {
            onLog("Mất kết nối mạng")
        }
    }
}
