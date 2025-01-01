package com.arafinsandbox.e_presensikotasolok.ui.attendance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceDetailScreen(record: AttendanceHistoryItem) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Attendance Details") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("ID: ${record.attendanceId}", style = MaterialTheme.typography.bodyLarge)
            Text("Entry Time: ${record.attendanceEntryTime ?: "No Data"}", style = MaterialTheme.typography.bodyMedium)
            Text("Exit Time: ${record.attendanceExitTime ?: "No Data"}", style = MaterialTheme.typography.bodyMedium)
            Text("Entry Status: ${record.attendanceEntryStatus ?: "No Data"}", style = MaterialTheme.typography.bodyMedium)
            Text("Exit Status: ${record.attendanceExitStatus ?: "No Data"}", style = MaterialTheme.typography.bodyMedium)
            Text("Description: ${record.attendanceEntryDescription ?: "No Data"}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
