package com.arafinsandbox.e_presensikotasolok.ui.attendance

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
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.utils.formatDateTime
import com.arafinsandbox.e_presensikotasolok.utils.parseDate
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.SwipeRefreshState
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceViewModel,
    onRetry: () -> Unit,
//    onNavigateToDetail: (AttendanceHistoryItem) -> Unit
    navController: NavController
) {
    val attendanceState by viewModel.attendanceState.collectAsState()
    val isRefreshing = remember { mutableStateOf(false) } // Track refreshing state

    // Filter data as before
    var fromDate by remember { mutableStateOf("") }
    var toDate by remember { mutableStateOf("") }
    val filteredAttendance = remember(attendanceState, fromDate, toDate) {
        if (attendanceState is AttendanceState.Success) {
            val data = (attendanceState as AttendanceState.Success).data
            if (fromDate.isEmpty() || toDate.isEmpty()) {
                data
            } else {
                data.filter { record ->
                    val entryDate = record.entryTime ?: return@filter false
                    val entryTime = parseDate(entryDate)
                    val fromTime = parseDate(fromDate)
                    val toTime = parseDate(toDate)
                    entryTime in fromTime..toTime
                }
            }
        } else emptyList()
    }

    Scaffold { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            AttendanceHistoryHeader()
            // Date range filter UI
            DateRangeFilter(
                fromDate = fromDate,
                toDate = toDate,
                onFromDateChange = { fromDate = it },
                onToDateChange = { toDate = it },
                onClearFilters = {
                    fromDate = ""
                    toDate = ""
                }
            )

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
                    SwipeRefresh(
                        state = SwipeRefreshState(isRefreshing.value),
                        onRefresh = {
                            isRefreshing.value = true
                            viewModel.fetchAttendanceHistory() // Refresh data
                            isRefreshing.value = false
                        }
                    ) {
                        if (filteredAttendance.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Data riwayat kehadiran tidak tersedia.")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = { viewModel.fetchAttendanceHistory() }) {
                                        Text(text = "Muat Ulang")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(filteredAttendance) { record ->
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
        }
    }
}


@Composable
fun AttendanceHistoryHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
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
            Text(
//                "Date: ${formatDateTime(record.entryTime)}",
                "Tanggal: ${record.date}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                "Status Presensi Masuk: ${record.status ?: "No Data"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Status Presensi Keluar: ${record.exitStatus ?: "No Data"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DateRangeFilter(
    fromDate: String,
    toDate: String,
    onFromDateChange: (String) -> Unit,
    onToDateChange: (String) -> Unit,
    onClearFilters: () -> Unit // Add callback for clear button
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // From Date Picker
        DatePickerButton(
            label = "From Date",
            date = fromDate,
            onDateSelected = onFromDateChange
        )
        Spacer(modifier = Modifier.width(16.dp))

        // To Date Picker
        DatePickerButton(
            label = "To Date",
            date = toDate,
            onDateSelected = onToDateChange
        )
        Spacer(modifier = Modifier.width(16.dp))

        // Clear Button
        OutlinedButton(onClick = onClearFilters) {
            Text("Clear")
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerButton(label: String, date: String, onDateSelected: (String) -> Unit) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, day ->
            val selectedDate = "$year-${month + 1}-$day"
            onDateSelected(selectedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    OutlinedButton(
        onClick = { datePickerDialog.show() }
    ) {
        Text(if (date.isEmpty()) label else date)
    }
}
