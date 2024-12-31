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
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.utils.formatDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceViewModel,
    onRetry: () -> Unit
) {
    val attendanceState by viewModel.attendanceState.collectAsState()

    Scaffold { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            // Add the Attendance History Header
            AttendanceHistoryHeader()

            // Handle attendance state
            when (attendanceState) {
                is AttendanceState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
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
                            .padding(16.dp),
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
                    if (data.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No attendance history available.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(data) { record ->
                                AttendanceCard(
                                    record = record,
                                    onClick = { /* Navigate to detail screen */ }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun AttendanceHistoryHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Riwayat Absensi",
            style = MaterialTheme.typography.headlineMedium // Adjust typography as needed
        )
        Spacer(modifier = Modifier.height(4.dp)) // Small spacing between heading and subheading
        Text(
            text = "Daftar riwayat absensi yang telah terdaftar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant // Subtle color for subheading
        )
    }
}

@Composable
fun AttendanceCard(record: AttendanceHistoryItem, onClick: () -> Unit) {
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
