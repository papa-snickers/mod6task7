package com.example.myapplication.presentation.ui

import android.Manifest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun BleScannerScreen() {
    val context = LocalContext.current
    val viewModel = remember { BleViewModel(context) }

    val devices by viewModel.devices.collectAsState()
    val heartRate by viewModel.heartRate.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    val permissionState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    LaunchedEffect(permissionState.allPermissionsGranted) {
        if (permissionState.allPermissionsGranted) {
            viewModel.startScan()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Монитор Сердечного Ритма", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (permissionState.allPermissionsGranted) {
                if (isScanning) viewModel.stopScan() else viewModel.startScan()
            } else {
                permissionState.launchMultiplePermissionRequest()
            }
        }) {
            Text(if (isScanning) "Перезапустить сканирование" else "Начать сканирование")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Heart Rate: ${heartRate ?: "—"} bpm",
            style = MaterialTheme.typography.headlineLarge
        )

        Text("Статус: $connectionState", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(devices) { device ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.connect(device) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(device.name ?: "Без имени", style = MaterialTheme.typography.titleMedium)
                        Text(device.address, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (connectionState == "Connected") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { viewModel.refreshData() }) { Text("Обновить") }
                Button(onClick = { viewModel.disconnect() }) { Text("Отключиться") }
            }
        }
    }
}