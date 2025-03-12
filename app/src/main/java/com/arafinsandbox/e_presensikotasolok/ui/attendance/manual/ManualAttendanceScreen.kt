package com.arafinsandbox.e_presensikotasolok.ui.attendance.manual

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAttendanceScreen(
    manualAttendanceViewModel: ManualAttendanceViewModel = viewModel(
        factory = ManualAttendanceViewModelFactory(
            LocalContext.current
        )
    ),
    navController: NavController
) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var isWorkOutside by remember { mutableStateOf(false) }
    var isFetchingLocation by remember { mutableStateOf(true) }
    val submissionState by manualAttendanceViewModel.submissionState.collectAsState()

    // Fetch user location on screen load
    LaunchedEffect(Unit) {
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
            return@LaunchedEffect
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                userLatLng = LatLng(location.latitude, location.longitude)
                isFetchingLocation = false
                Log.d("ManualAttendanceScreen", "User location: $userLatLng")
            } else {
                isFetchingLocation = false
                Toast.makeText(context, "Failed to retrieve location.", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            isFetchingLocation = false
            Toast.makeText(context, "Error retrieving location: ${it.message}", Toast.LENGTH_SHORT)
                .show()
        }
    }

    var description by remember { mutableStateOf("") }
    val (checkedState, onStateChange) = remember { mutableStateOf(false) }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedFileUri = uri
    }

    if (isFetchingLocation) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Presensi Manual") }) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (selectedFileUri != null && userLatLng != null) {
                            val file = selectedFileUri!!.toMultipartBodyPart(
                                context,
                                "attendance_file_evidence"
                            )
                            manualAttendanceViewModel.submitManualAttendance(
                                userLatLng = userLatLng!!,
                                file = file,
                                description = description,
                                isWorkOutside = if (isWorkOutside) 1 else 0, // Pass boolean value
                                onSuccess = { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onError = { error ->
                                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                                }
                            )

                        } else {
                            Toast.makeText(
                                context,
                                "Masukkan foto atau file pendukung presensi",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.padding(16.dp),
//                    enabled = submissionState !is SubmissionState.Loading
                ) {
                    if (submissionState is SubmissionState.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Default.Send, contentDescription = "Submit Attendance")
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Presensi manual digunakan jika Anda bekerja di luar kantor atau mengalami kendala dengan fitur presensi.",
                        modifier = Modifier
                            .padding(16.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Presensi") },
                    placeholder = { Text("Alasan menggunakan Presensi Manual") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = submissionState !is SubmissionState.Loading
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Dinas di luar kantor?")
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = isWorkOutside,
                        onCheckedChange = { isWorkOutside = it }
                    )
                }
                Button(
                    onClick = { filePickerLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pilih File Bukti untuk Presensi Manual")
                }

                selectedFileUri?.let {
                    Text(
                        text = "File yang dipilih: ${it.lastPathSegment}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if (submissionState is SubmissionState.Error) {
                    Text(
                        text = (submissionState as SubmissionState.Error).error,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}


fun Uri.toMultipartBodyPart(context: Context, partName: String): MultipartBody.Part {
    val contentResolver = context.contentResolver
    val inputStream = contentResolver.openInputStream(this)
    val file = File(context.cacheDir, contentResolver.getFileName(this))
    inputStream?.copyTo(file.outputStream())
    val requestBody = file.asRequestBody("application/octet-stream".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, file.name, requestBody)
}

fun ContentResolver.getFileName(uri: Uri): String {
    val cursor = query(uri, null, null, null, null) ?: return ""
    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    cursor.moveToFirst()
    val name = cursor.getString(nameIndex)
    cursor.close()
    return name
}
