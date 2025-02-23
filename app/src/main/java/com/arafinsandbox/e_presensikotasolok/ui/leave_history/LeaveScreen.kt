package com.arafinsandbox.e_presensikotasolok.ui.leave_history

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveHistoriesItem
import com.example.compose.errorLight
import com.example.compose.onSurfaceLight
import com.example.compose.onSurfaceVariantDarkHighContrast
import com.example.compose.primaryLight
import com.example.compose.secondaryLight
import com.example.compose.surfaceLight
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    leaveViewModel: LeaveViewModel = viewModel(factory = LeaveViewModelFactory(LocalContext.current)),
    navController: NavController
) {
    val leaveState by leaveViewModel.leaveState.collectAsState()

    // Log to confirm LaunchedEffect execution
    LaunchedEffect(Unit) {
        Log.d("LeaveScreen", "LaunchedEffect triggered")
        leaveViewModel.fetchLeaveData()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Riwayat Pengajuan Cuti") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("leave_submission") }) {
                Icon(Icons.Default.Add, contentDescription = "Add Leave")
            }
        }
    ) { paddingValues ->
        when (leaveState) {
            is LeaveState.Loading -> {
                Log.d("LeaveScreen", "State: Loading")
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is LeaveState.Error -> {
                val errorMessage = (leaveState as LeaveState.Error).message
                Log.e("LeaveScreen", "State: Error -> $errorMessage")
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { leaveViewModel.fetchLeaveData() }) {
                            Text("Retry")
                        }
                    }
                }
            }

            is LeaveState.Success -> {
                val data = (leaveState as LeaveState.Success).data
                Log.d("LeaveScreen", "State: Success -> Data size: ${data.size}")

                if (data.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada data cuti yang tersedia.")
                    }
                } else {
                    Column(modifier = Modifier.padding(paddingValues)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Pengajuan cuti yang sedang diulas akan otomatis berubah menjadi 'Ditolak' jika Anda mengajukan cuti baru.",
                                modifier = Modifier
                                    .padding(16.dp),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            items(data) { item ->
                                LeaveItemCard(item)
                            }
                        }
                    }

                }
            }
        }
    }
}


@Composable
fun LeaveItemCard(item: LeaveHistoriesItem) {
    val backgroundColor = getStatusColor(item.leaveHistoryStatus)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor) // Use CardDefaults for background
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Jenis Cuti: ${item.leaveHistoryType ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge,
                color = onSurfaceVariantDarkHighContrast // Text color for better contrast
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Periode Cuti: ${
                    formatReadableDate(item.leaveHistoryFrom)
                } - ${
                    formatReadableDate(item.leaveHistoryTo)
                }",
                style = MaterialTheme.typography.bodyMedium,
                color = onSurfaceVariantDarkHighContrast // Text color for better contrast
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Status Pengajuan: ${item.leaveHistoryStatus ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium,
                color = onSurfaceVariantDarkHighContrast // Text color for better contrast
            )
        }
    }
}


// Format date to "18 Desember 2024"
fun formatReadableDate(dateString: String?): String {
    if (dateString.isNullOrEmpty()) return "N/A"
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id"))
        val date = inputFormat.parse(dateString)
        outputFormat.format(date)
    } catch (e: Exception) {
        "N/A"
    }
}


fun getStatusColor(status: String?): Color {
    return when (status?.lowercase(Locale.getDefault())) {
        "in review" -> primaryLight // Blue color
        "approved" -> secondaryLight // Green color
        "rejected" -> errorLight // Red color
        else -> surfaceLight // Default surface color
    }
}
