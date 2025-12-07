//package com.example.androidappmanagement.ui
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.Button
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.example.androidappmanagement.model.LogItem
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//@Composable
//fun MainScreen(
//    logs: List<LogItem>,
//    onRequestLocation: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Surface(
//        modifier = modifier.fillMaxSize()
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(16.dp)
//        ) {
//            Text(
//                text = "MDM mini - Nhật ký thiết bị",
//                style = MaterialTheme.typography.titleLarge
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Button(onClick = onRequestLocation) {
//                Text(text = "Ghi vị trí hiện tại")
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            Text(
//                text = "Nhật ký:",
//                style = MaterialTheme.typography.titleMedium
//            )
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            LazyColumn(
//                modifier = Modifier.fillMaxSize()
//            ) {
//                items(logs) { log ->
//                    LogRow(logItem = log)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun LogRow(logItem: LogItem) {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 6.dp)
//    ) {
//        Text(
//            text = formatTime(logItem.timestamp),
//            style = MaterialTheme.typography.labelSmall
//        )
//        Text(
//            text = logItem.message,
//            style = MaterialTheme.typography.bodyMedium
//        )
//    }
//}
//
//private fun formatTime(timestamp: Long): String {
//    val sdf = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault())
//    return sdf.format(Date(timestamp))
//}
//CODE TRÊN UI KHÔNG ĐẸP


package com.example.androidappmanagement.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.androidappmanagement.model.LogItem
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(
    logs: List<LogItem>,
    onRequestLocation: () -> Unit
) {
    // Safe area fix để không dính camera
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(insets)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "MDM mini – Nhật ký thiết bị",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRequestLocation,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.Start)
        ) {
            Text(text = "Ghi vị trí hiện tại")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Nhật ký",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(logs) { log ->
                LogCard(logItem = log)
            }
        }
    }
}

@Composable
fun LogCard(logItem: LogItem) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSystemInDarkTheme()) Color(0xFF1E1E1E) else Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = formatTime(logItem.timestamp),
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = logItem.message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
