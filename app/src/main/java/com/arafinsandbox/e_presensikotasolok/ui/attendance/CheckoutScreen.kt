package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    checkoutViewModel: CheckoutViewModel = viewModel(factory = CheckoutViewModelFactory(LocalContext.current)),
    navController: NavController
) {
    val context = LocalContext.current
    val fusedLocationClient =
        remember { LocationServices.getFusedLocationProviderClient(context) }// State to control the dialog visibility
    var showDialog by remember { mutableStateOf(false) }

    val checkoutState by checkoutViewModel.checkoutState.collectAsState()

    // User location state
    var userLatLng by remember { mutableStateOf<LatLng?>(null) }

    // Location permission handling
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return@rememberLauncherForActivityResult
            }
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    userLatLng = LatLng(location.latitude, location.longitude)
                    Log.d("CheckoutScreen", "User location: $userLatLng")
                } else {
                    Toast.makeText(context, "Failed to retrieve location.", Toast.LENGTH_SHORT)
                        .show()
                }
            }.addOnFailureListener {
                Toast.makeText(
                    context,
                    "Error retrieving location: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(context, "Location permission denied.", Toast.LENGTH_SHORT).show()
        }
    }

    // Request location on screen load
    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    var exitDescription by remember { mutableStateOf("") }
    var logbookRating by remember { mutableStateOf(1) }
    var logbookDescription by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Attendance Check-Out") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Input Fields
            OutlinedTextField(
                value = exitDescription,
                onValueChange = { exitDescription = it },
                label = { Text("Apa yang Anda kerjakan hari ini?") },
                placeholder = { Text("Opsional") },
                modifier = Modifier.fillMaxWidth(),
                enabled = checkoutState !is CheckoutState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownMenu(
                label = { Text("Bagaimana pengalaman bekerja Anda hari ini? (1 buruk, 5 terbaik)") },
                options = (1..5).toList(),
                selectedOption = logbookRating,
                onOptionSelected = { logbookRating = it },
//                enabled = checkoutState !is CheckoutState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = logbookDescription,
                onValueChange = { logbookDescription = it },
                label = { Text("Isi Logbook") },
                placeholder = { Text("Ceritakan pengalaman kerja Anda hari ini") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                enabled = checkoutState !is CheckoutState.Loading
            )

            Spacer(modifier = Modifier.weight(1f)) // Push the button to the bottom

            // Submit Button
//            Button(
//                onClick = {
//                    if (userLatLng != null) {
//                        checkoutViewModel.submitCheckout(
//                            userLatLng = userLatLng!!,
//                            exitDescription = exitDescription,
//                            logbookRating = logbookRating,
//                            logbookDescription = logbookDescription,
//                            onSuccess = { message ->
//                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
//                                navController.popBackStack()
//                            },
//                            onError = { error ->
//                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
//                            }
//                        )
//                    } else {
//                        Toast.makeText(context, "Location is not available.", Toast.LENGTH_SHORT).show()
//                    }
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(48.dp),
//                enabled = checkoutState !is CheckoutState.Loading
//            ) {
//                if (checkoutState is CheckoutState.Loading) {
//                    CircularProgressIndicator(
//                        color = Color.White,
//                        modifier = Modifier.size(24.dp)
//                    )
//                } else {
//                    Text("Submit Check-Out")
//                }
//            }

            // Submit Button
            Button(
                onClick = {
                    showDialog = true // Show confirmation dialog
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = checkoutState !is CheckoutState.Loading
            ) {
                if (checkoutState is CheckoutState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text("Submit Check-Out")
                }
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Konfirmasi", style = MaterialTheme.typography.titleLarge) },
                    text = { Text("Apakah data logbook sudah sesuai?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDialog = false // Dismiss the dialog

                                if (userLatLng != null) {
                                    checkoutViewModel.submitCheckout(
                                        userLatLng = userLatLng!!,
                                        exitDescription = exitDescription,
                                        logbookRating = logbookRating,
                                        logbookDescription = logbookDescription,
                                        onSuccess = { message ->
                                            Toast.makeText(context, message, Toast.LENGTH_SHORT)
                                                .show()
                                            navController.popBackStack()
                                        },
                                        onError = { error ->
                                            Toast.makeText(context, error, Toast.LENGTH_SHORT)
                                                .show()
                                        }
                                    )
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Location is not available.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        ) {
                            Text("Kirim Logbook")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}


@Composable
fun DropdownMenu(
    label: @Composable () -> Unit,
    options: List<Int>,
    selectedOption: Int,
    onOptionSelected: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Rating: $selectedOption")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(text = option.toString()) }, onClick = {
                    expanded = false
                    onOptionSelected(option)
                })
            }
        }
    }
}

