package com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.utils.isMockLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeScannerScreen(
    navController: NavController,
    qrCodeViewModel: QRCodeViewModel, // Assuming QRCodeViewModel is defined elsewhere
    userLatLng: LatLng,
    deviceId: String,
    // Modified: onSubmissionSuccess now takes attendanceId
    onSubmissionSuccess: (String, String) -> Unit, // Callback for successful submission with attendanceId
    onSubmissionError: (String) -> Unit,
    onScanCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember { mutableStateOf(false) }
    val isProcessed = remember { mutableStateOf(false) } // Track if scan is processed
    val fusedLocationProviderClient =
        remember { LocationServices.getFusedLocationProviderClient(context) }
    var showDialog by remember { mutableStateOf(false) }
    var shouldNavigateHome by remember { mutableStateOf(false) }

    var showErrorDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }
    var scannedAttendanceId by remember { mutableStateOf("") } // Store the attendance ID

    // Handle error response
    val onError: (String) -> Unit = { message ->
        dialogMessage = message
        showErrorDialog = true // Show error AlertDialog
    }

    // Handle success response
    // Modified: onSuccess now receives the attendanceId
    val onSuccess: (String, String?) -> Unit = { message, attendanceId ->
        dialogMessage = message
        if (attendanceId != null) {
            scannedAttendanceId = attendanceId
        } // Store the received attendance ID
        showSuccessDialog = true // Show success AlertDialog
    }

    DisposableEffect(lifecycleOwner) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    shouldNavigateHome = true // Mark as needing redirection
                }

                Lifecycle.Event.ON_START -> {
                    if (shouldNavigateHome) {
                        showDialog = true
                    }
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose { lifecycleOwner.lifecycle.removeObserver(lifecycleObserver) }
    }

    // Redirect to home safely (This dialog is for general app lifecycle warnings)
    LaunchedEffect(showDialog) {
        if (showDialog) {
            delay(5000) // Small delay to ensure lifecycle stabilization
            navController.navigate("home") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
            showDialog = false
        }
    }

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

        // Mock Location Check
        fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
            if (location != null && location.isMockLocation()) {
                shouldNavigateHome = true
                showDialog = true
            }
        }.addOnFailureListener {
            Log.e("AttendanceScreen", "Failed to fetch location: ${it.message}")
        }
    }

    // Request permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    // Request camera permission on screen load
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasCameraPermission) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Camera permission is required to scan QR codes.",
                color = Color.Red.toArgb().let { androidx.compose.ui.graphics.Color(it) }, // Convert to Compose Color
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            val previewView = remember { PreviewView(context) }
            val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
            val barcodeScanner = BarcodeScanning.getClient()

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            ) {
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(
                                ContextCompat.getMainExecutor(context)
                            ) { imageProxy ->
                                processImageProxy(
                                    barcodeScanner = barcodeScanner,
                                    imageProxy = imageProxy,
                                    onQrCodeScanned = { qrCode ->
                                        Log.d("QRCodeScannerScreen", "QR Code Scanned: $qrCode")

                                        // Call ViewModel to submit attendance
                                        qrCodeViewModel.submitAttendance(
                                            qrCode = qrCode,
                                            userLatLng = userLatLng,
                                            deviceId = deviceId,
                                            onSuccess = onSuccess, // Pass the modified onSuccess
                                            onError = onError
                                        )
                                    },
                                    isProcessed = isProcessed // Prevent multiple scans
                                )
                            }
                        }

                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build()

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        Log.e("QRCodeScannerScreen", "Use case binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(context))
            }

            // Overlay with Dashed Rectangle
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
            ) {
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                val rectWidth = size.width * 0.8f
                val rectHeight = size.height * 0.4f
                val startX = (size.width - rectWidth) / 2
                val startY = (size.height - rectHeight) / 2

                drawRoundRect(
                    color = Color.White,
                    style = Stroke(width = 5.dp.toPx(), pathEffect = pathEffect),
                    topLeft = Offset(startX, startY),
                    size = Size(rectWidth, rectHeight),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }

            // Cancel Button
            TextButton(
                onClick = { onScanCancel() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text("Cancel", color = Color.White)
            }
        }
    }

    // Show warning dialog for mock location/app lifecycle
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Peringatan!", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Pastikan Anda berada di aplikasi selama presensi.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    navController.navigate("home") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Error Dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Peringatan") },
            text = { Text(dialogMessage) },
            confirmButton = {
                TextButton(onClick = {
                    showErrorDialog = false
                    navController.navigate("home") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Success Dialog (Navigates to AttendanceMonitoringScreen when dismissed)
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Presensi Berhasil!") },
            text = { Text(dialogMessage) },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    // Navigate to AttendanceMonitoringScreen with the attendanceId
                    navController.navigate("attendance_monitor/${scannedAttendanceId}") {
                        // Clear the back stack up to the start destination to prevent going back to QR scanner
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }) {
                    Text("OK")
                }
            }
        )
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
fun processImageProxy(
    barcodeScanner: BarcodeScanner,
    imageProxy: ImageProxy,
    onQrCodeScanned: (String) -> Unit,
    isProcessed: MutableState<Boolean>
) {
    val mediaImage = imageProxy.image

    if (mediaImage != null && !isProcessed.value) {
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                var foundValidQrCode = false

                // ✅ Use a regular for loop instead of forEach
                for (barcode in barcodes) {
                    barcode.rawValue?.let { qrCode ->
                        if (!isProcessed.value) {
                            Log.d("QRCodeScanner", "QR Code Scanned Successfully: $qrCode")

                            isProcessed.value = true // Mark as processed to prevent multiple scans
                            onQrCodeScanned(qrCode) // Trigger success callback
                            foundValidQrCode = true
                            return@addOnSuccessListener // ✅ This works because it's a normal for-loop
                        }
                    }
                }

                if (!foundValidQrCode) {
                    Log.w("QRCodeScanner", "Invalid QR Code detected. Resetting scanner.")
                    isProcessed.value = false // Reset the scanner if no valid QR code was found
                }

                imageProxy.close() // Always close the image proxy to free resources
            }
            .addOnFailureListener {
                Log.e("QRCodeScanner", "Barcode scanning failed", it)
                isProcessed.value = false // Reset scanning state after failure
                imageProxy.close() // Ensure resources are released
            }
    } else {
        imageProxy.close() // Close the proxy even if the image is null
    }
}

