package com.example.androidappmanagement

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.androidappmanagement.receiver.BatteryReceiver
import com.example.androidappmanagement.receiver.NetworkReceiver
import com.example.androidappmanagement.receiver.ScreenReceiver
//import com.example.androidappmanagement.ui.AndroidAppManagementTheme
import com.example.androidappmanagement.ui.MainScreen
import com.example.androidappmanagement.ui.MainViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.androidappmanagement.ui.theme.AndroidAppManagementTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private var screenReceiver: ScreenReceiver? = null
    private var networkReceiver: NetworkReceiver? = null
    private var batteryReceiver: BatteryReceiver? = null

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                logCurrentLocation()
            } else {
                viewModel.addLog("Người dùng từ chối cấp quyền vị trí")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AndroidAppManagementTheme {
                val logs by viewModel.logs.collectAsState()

                MainScreen(
                    logs = logs,
                    onRequestLocation = { checkLocationPermissionAndLog() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceivers()
    }

    override fun onStop() {
        super.onStop()
        unregisterReceivers()
    }

    private fun registerReceivers() {
        // Màn hình bật/tắt
        if (screenReceiver == null) {
            screenReceiver = ScreenReceiver { msg ->
                viewModel.addLog(msg)
            }
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
            registerReceiver(screenReceiver, filter)
        }

        // Trạng thái mạng
        if (networkReceiver == null) {
            networkReceiver = NetworkReceiver { msg ->
                viewModel.addLog(msg)
            }
            val filter = IntentFilter().apply {
                addAction("android.net.conn.CONNECTIVITY_CHANGE")
            }
            registerReceiver(networkReceiver, filter)
        }

        // Mức pin
        if (batteryReceiver == null) {
            batteryReceiver = BatteryReceiver { msg ->
                viewModel.addLog(msg)
            }
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            registerReceiver(batteryReceiver, filter)
        }
    }

    private fun unregisterReceivers() {
        screenReceiver?.let { unregisterReceiver(it) }
        screenReceiver = null

        networkReceiver?.let { unregisterReceiver(it) }
        networkReceiver = null

        batteryReceiver?.let { unregisterReceiver(it) }
        batteryReceiver = null
    }

    private fun checkLocationPermissionAndLog() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            logCurrentLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun logCurrentLocation() {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            viewModel.addLog("Không thể lấy vị trí: GPS và mạng đều đang tắt")
            return
        }

        val provider = when {
            isGpsEnabled -> LocationManager.GPS_PROVIDER
            else -> LocationManager.NETWORK_PROVIDER
        }

        try {
            val lastLocation = locationManager.getLastKnownLocation(provider)
            if (lastLocation != null) {
                logLocation(lastLocation)
            } else {
                viewModel.addLog("Không có vị trí gần nhất, đang yêu cầu cập nhật mới...")
                requestSingleLocationUpdate(locationManager, provider)
            }
        } catch (e: SecurityException) {
            viewModel.addLog("Lỗi bảo mật khi lấy vị trí: ${e.message}")
        }
    }

    private fun requestSingleLocationUpdate(
        locationManager: LocationManager,
        provider: String
    ) {
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                logLocation(location)
                locationManager.removeUpdates(this)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

            override fun onProviderEnabled(provider: String) {}

            override fun onProviderDisabled(provider: String) {}
        }

        try {
            locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (e: SecurityException) {
            viewModel.addLog("Không đủ quyền để yêu cầu cập nhật vị trí: ${e.message}")
        }
    }

    private fun logLocation(location: Location) {
        val msg = "Vị trí hiện tại: (${location.latitude}, ${location.longitude})"
        viewModel.addLog(msg)
    }
}
