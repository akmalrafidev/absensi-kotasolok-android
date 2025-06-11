package com.arafinsandbox.e_presensikotasolok.ui.splash_screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.R
import com.arafinsandbox.e_presensikotasolok.utils.AuthHelper
import kotlinx.coroutines.delay
import kotlin.system.exitProcess

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    // State to hold the list of detected fake GPS app package names
    var detectedFakeGpsApps by remember { mutableStateOf<List<String>>(emptyList()) }
    var showFakeGpsWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val detectedApps = isFakeGPSAppInstalled(context)
        if (detectedApps.isNotEmpty()) {
            detectedFakeGpsApps = detectedApps
            showFakeGpsWarning = true
        } else {
            val isAuthenticated = AuthHelper.isUserAuthenticated(context)
            if (isAuthenticated) {
                navController.navigate("home") {
                    popUpTo("splash") { inclusive = true }
                }
            } else {
                delay(3000) // 3-second delay
                navController.navigate("login") {
                    popUpTo("splash") { inclusive = true }
                }
            }
        }
    }

    if (showFakeGpsWarning) {
        // Pass the detected apps list to the dialog
        FakeGPSWarningDialog(context, detectedFakeGpsApps)
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_eattend_round),
                contentDescription = "Splash Logo",
                modifier = Modifier.size(128.dp)
            )
        }
    }
}


@Composable
fun FakeGPSWarningDialog(context: Context, detectedApps: List<String>) {
    AlertDialog(
        onDismissRequest = { exitProcess(0) }, // Force exit when dismissed
        title = { Text("Fake GPS Terdeteksi!") },
        text = {
            Text(
                "Mohon untuk uninstall aplikasi Fake GPS berikut untuk melanjutkan:\n\n" +
                        detectedApps.joinToString(separator = "\n- ", prefix = "- ")
            )
        },
        confirmButton = {
            Button(onClick = { exitProcess(0) }) { // Force app close
                Text("Tutup")
            }
        }
    )
}

/**
 * Checks if any known fake GPS applications are installed on the device.
 * Returns a list of package names of detected fake GPS apps.
 */
fun isFakeGPSAppInstalled(context: Context): List<String> {
    val pm = context.packageManager
    val detectedFakeApps = mutableListOf<String>()

    // Expanded list of common fake GPS app package names
    val fakeGPSApps = listOf(
        "com.lexa.fakegps",
        "com.blogspot.newapphorizons.fakegps",
        "com.fakegps.mock",
        "com.gpsjoystick",
        "com.locationchanger.fakegps",
        "com.mobile.fakelocation",
        "fake.gps.location.emulator",
        "com.incorporateapps.fakegps.fre",
        "ru.gavrikov.mocklocations",
        "com.incorporateapps.fakegps.run",
        "com.fakegps.floater",
        "com.fakegps.locationchanger",
        "com.incorporateapps.fakegps.go",
        "org.hola.gpslocation",
        "com.theappninjas.gpsjoystick",
        "com.fakegps.free",
        "com.expertapp.fakegps",
        "com.fakegps.movement",
        "com.hola.fakegps",
        "com.bytedev.fakegps",
        "com.spoofer.go",
        "com.fakegps.pro",
        "com.theappninjas.fakegpsjoystick",
        "com.rosteam.gpsemulator",
        "com.fakegps.locationchangerpro",
        "com.fakegps.fakegpsjoystick",
        "com.virtualfakegps.joystick",
        "com.fakegps.locationchangerfree",
        "com.gpsspoof.pro",
        "com.gpsjoystick.advanced",
        "com.gpsfaker.fakegps",
        "com.fakegpspro.android",
        // Additional packages as per our previous discussion:
        "com.peoplenapp.fakegps",
        "com.xdoapp.fakegps",
        "com.location.changer",
        "com.eandroid.fakegps",
        "com.gta.fakegps",
        "com.incorporateapps.fakegps.mocklocation",
        "com.apps.fakegps.location",
        "com.byteRev.fakegps",
        "com.byteRev.locationchanger",
        "com.fakegps.free.mock",
        "com.pokemongo.fakegps",
        "com.appninjas.joystick",
        "com.just4funtools.fakegpslocationprofessional",
        "com.privgps",
        "com.locha.locachange",
        "com.imyfone.anyto",
        "com.itoolab.anygo",
        "com.vidatech.gmocker",
        "com.vps.fakegps",
        "com.vrt.fakegps",
        "com.android.fakegps",
        "com.mock.location.spoofer"
    )

    // For Android 11 (API 30) and above, <queries> tag is essential in AndroidManifest.xml
    // to make getPackageInfo() work for non-system apps you don't directly interact with.
    // Ensure your AndroidManifest.xml has the <queries> block as discussed previously.

    for (packageName in fakeGPSApps) {
        try {
            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES) // GET_ACTIVITIES implies it's an app that can be launched
            Log.e("FakeGPSDetection", "⚠️ Fake GPS app detected: $packageName")
            detectedFakeApps.add(packageName) // Add to the list
        } catch (e: PackageManager.NameNotFoundException) {
            // App not found, continue checking others
            Log.d("FakeGPSDetection", "✅ Not found: $packageName")
        } catch (e: Exception) {
            // Catch any other potential exceptions during package info retrieval
            Log.e("FakeGPSDetection", "Error checking package $packageName: ${e.message}")
        }
    }

    if (detectedFakeApps.isNotEmpty()) {
        Log.e("FakeGPSDetection", "Total Fake GPS apps detected: ${detectedFakeApps.size}")
    } else {
        Log.d("FakeGPSDetection", "✅ No Fake GPS apps detected")
    }

    return detectedFakeApps
}
