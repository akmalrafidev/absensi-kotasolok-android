package com.arafinsandbox.e_presensikotasolok.ui.leave_history

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveRequest
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveSubmissionFormScreen(
    leaveSubmissionViewModel: LeaveSubmissionViewModel = viewModel(
        factory = LeaveSubmissionViewModelFactory(
            LocalContext.current
        )
    ),
    navController: NavController
) {
    val submissionState by leaveSubmissionViewModel.submissionState.collectAsState()
    val context = LocalContext.current

    // Form state
    var fromDate by remember { mutableStateOf("") }
    var toDate by remember { mutableStateOf("") }
    var leaveType by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val isLoading = submissionState is SubmissionState.Loading
    val isFormEnabled = !isLoading

    // Observe submissionState and navigate back on success
    LaunchedEffect(submissionState) {
        if (submissionState is SubmissionState.Success) {
            Toast.makeText(context, (submissionState as SubmissionState.Success).message, Toast.LENGTH_SHORT).show()
            leaveSubmissionViewModel.resetSubmissionState() // Reset state to prevent persistence
            navController.popBackStack() // Navigate back to LeaveScreen
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pengajuan Cuti") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Date Picker for Leave From
            DatePickerFieldWithButton(
                label = "Pilih Tanggal Awal Cuti",
                date = fromDate,
                onDateSelected = { fromDate = it },
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date Picker for Leave To
            DatePickerFieldWithButton(
                label = "Pilih Tanggal Akhir Cuti",
                date = toDate,
                onDateSelected = { selectedDate ->
                    if (selectedDate >= fromDate) {
                        toDate = selectedDate
                    } else {
                        Toast.makeText(context, "Pastikan tanggal yang dipilih valid.", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown for Leave Type
            DropdownLeaveTypeField(
                label = "Jenis Cuti",
                options = listOf(
                    "Sick",
                    "Maternity",
                    "Yearly",
                    "Important Reasons",
//                    "Major",
//                    "Other"
                ),
                selectedOption = leaveType,
                onOptionSelected = { leaveType = it },
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Address
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Alamat selama cuti") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Phone
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Nomor telpon selama cuti") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi pengajuan cuti") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = {
                    if (fromDate.isEmpty() || toDate.isEmpty() || leaveType.isEmpty() || address.isEmpty() || phone.isEmpty() || description.isEmpty()) {
                        Toast.makeText(context, "Mohon isi semua form.", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        val leaveRequest = LeaveRequest(
                            leave_history_from = fromDate,
                            leave_history_to = toDate,
                            leave_history_type = leaveType,
                            leave_history_address = address,
                            leave_history_phone = phone,
                            leave_history_description = description
                        )
                        leaveSubmissionViewModel.submitLeaveRequest(leaveRequest)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormEnabled
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text("Kirim Pengajuan Cuti")
                }
            }
        }

        // Handle Snackbar for Error
        if (submissionState is SubmissionState.Error) {
            val errorMessage = (submissionState as SubmissionState.Error).error
            LaunchedEffect(errorMessage) {
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                leaveSubmissionViewModel.resetSubmissionState() // Reset state after error
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownLeaveTypeField(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            enabled = enabled
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun DatePickerFieldWithButton(
    label: String,
    date: String,
    onDateSelected: (String) -> Unit,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog && enabled) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay
                )
                onDateSelected(formattedDate)
                showDialog = false
            },
            year,
            month,
            day
        )

        // Set the minimum date to today
        datePickerDialog.datePicker.minDate = calendar.timeInMillis

        // Show the dialog
        datePickerDialog.show()
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (date.isEmpty()) "Tanggal belum terpilih" else date,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled
        ) {
            Text(label)
        }
    }
}




//@Composable
//fun DatePickerField(
//    label: String,
//    date: String,
//    onDateSelected: (String) -> Unit
//) {
//    val context = LocalContext.current
//    var showDialog by remember { mutableStateOf(false) }
//
//    Log.d("DatePickerField", "Composed for $label with date: $date")
//
//    // Show the DatePickerDialog when triggered
//    if (showDialog) {
//        val calendar = Calendar.getInstance()
//        val year = calendar.get(Calendar.YEAR)
//        val month = calendar.get(Calendar.MONTH)
//        val day = calendar.get(Calendar.DAY_OF_MONTH)
//
//        DatePickerDialog(
//            context,
//            { _, selectedYear, selectedMonth, selectedDay ->
//                val formattedDate = String.format(
//                    "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay
//                )
//                Log.d("DatePickerField", "Date selected for $label: $formattedDate")
//                onDateSelected(formattedDate)
//                showDialog = false
//            },
//            year,
//            month,
//            day
//        ).show()
//    }
//
//    // Wrapper for OutlinedTextField with clickable
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable {
//                Log.d("DatePickerField", "Box clicked for $label")
//                showDialog = true
//            },
//    ) {
//        OutlinedTextField(
//            value = date,
//            onValueChange = {},
//            label = { Text(label) },
//            modifier = Modifier.fillMaxWidth(), // Only styling, no click here
//            readOnly = true,
//            trailingIcon = {
//                Icon(Icons.Default.DateRange, contentDescription = "Pick Date")
//            }
//        )
//    }
//}






