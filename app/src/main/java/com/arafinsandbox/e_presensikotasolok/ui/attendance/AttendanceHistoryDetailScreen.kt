package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.data.model.DetailUserAttendanceData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailAttendanceScreen(
    attendanceId: Int,
    viewModel: DetailAttendanceViewModel = viewModel(factory = DetailAttendanceViewModelFactory(LocalContext.current))
) {
    val attendanceDetailState by viewModel.attendanceDetailState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchAttendanceDetail(attendanceId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Attendance Detail") })
        }
    ) { paddingValues ->
        when (attendanceDetailState) {
            is AttendanceDetailState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AttendanceDetailState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = (attendanceDetailState as AttendanceDetailState.Error).message,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is AttendanceDetailState.Success -> {
                val data = (attendanceDetailState as AttendanceDetailState.Success).data
                if (data != null) {
                    DetailAttendanceContent(data)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No data available.")
                    }
                }
            }
        }
    }
}


@Composable
fun DetailAttendanceContent(data: DetailUserAttendanceData) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            Text("Attendance Information", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            DetailRow(label = "Attendance ID", value = data.attendanceId?.toString() ?: "N/A")
            DetailRow(label = "Entry Time", value = data.attendanceEntryTime ?: "N/A")
            DetailRow(label = "Entry Status", value = data.attendanceEntryStatus ?: "N/A")
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("User Information", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            DetailRow(
                label = "Name",
                value = "${data.detailUserAttendanceUser?.userFirstName ?: "N/A"} ${data.detailUserAttendanceUser?.userLastName ?: ""}"
            )
            DetailRow(label = "NIP", value = data.detailUserAttendanceUser?.userNip ?: "N/A")
            DetailRow(
                label = "Job Title",
                value = data.detailUserAttendanceUser?.userJobTitle ?: "N/A"
            )
            DetailRow(
                label = "Work Period",
                value = data.detailUserAttendanceUser?.userWorkPeriod ?: "N/A"
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}


