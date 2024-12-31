package com.arafinsandbox.e_presensikotasolok.ui.attendance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryRecord
import com.arafinsandbox.e_presensikotasolok.utils.formatDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceViewModel,
    onRetry: () -> Unit // Retry callback
) {
    val attendanceState by viewModel.attendanceState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (attendanceState) {
            is AttendanceState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AttendanceState.Error -> {
                val errorMessage = (attendanceState as AttendanceState.Error).message
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(errorMessage)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }
            }
            is AttendanceState.Success -> {
                val data = (attendanceState as AttendanceState.Success).data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(data) { record ->
                        AttendanceCard(
                            record = record,
                            onClick = { navController.navigate("attendance_detail/${record.attendanceId}") }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}


@Composable
fun AttendanceCard(record: AttendanceHistoryRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Date: ${formatDateTime(record.attendanceEntryTime)}", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Entry Status: ${record.attendanceEntryStatus ?: "No Data"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Exit Status: ${record.attendanceExitStatus ?: "No Data"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
