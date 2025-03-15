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
    var showFakeGpsWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isFakeGPSAppInstalled(context)) {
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
        FakeGPSWarningDialog(context)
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
fun FakeGPSWarningDialog(context: Context) {
    AlertDialog(
        onDismissRequest = { exitProcess(0) }, // Force exit when dismissed
        title = { Text("Fake GPS Terdeteksi!") },
        text = { Text("Mohon untuk uninstall aplikasi Fake GPS untuk melanjutkan.") },
        confirmButton = {
            Button(onClick = { exitProcess(0) }) { // Force app close
                Text("Tutup")
            }
        }
    )
}

fun isFakeGPSAppInstalled(context: Context): Boolean {
    val pm = context.packageManager
    val fakeGPSApps = listOf(
//        "com.lexa.fakegps",               // Fake GPS Location
//        "com.blogspot.newapphorizons.fakegps", // Fake GPS
//        "com.fakegps.mock",               // Mock GPS with joystick
//        "com.gpsjoystick",                // GPS Joystick
//        "com.locationchanger.fakegps",     // Location Changer - Fake GPS
//        "com.incorporateapps.fakegps.fre", // Fake GPS Location Spoofer
//        "com.locachange.fakegps",         // LocaChange
//        "com.anyto.fakegps",              // AnyTo
//        "com.gpsemulator.fakegps",        // GPS Emulator
//        "com.mocklocations.fakegps",      // Mock Locations (Fake GPS Path)
//        "com.ispoofer.fakegps",           // iSpoofer
//        "com.itools.fakegps",             // iTools
//        "com.floater.fakegps",            // Fake GPS Location – Floater
//        "com.joystick.fakegps",           // Fake GPS Location And Joystick
//        "com.redmondpie.fakegps"          // RedmondPie Fake GPS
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
        "com.fakegpspro.android"
    )

    for (packageName in fakeGPSApps) {
        try {
            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            Log.e("FakeGPSDetection", "⚠️ Fake GPS app detected: $packageName")
            return true // Fake GPS app found
        } catch (e: PackageManager.NameNotFoundException) {
            Log.d("FakeGPSDetection", "✅ Not found: $packageName")
            continue
        }
    }
    Log.d("FakeGPSDetection", "✅ No Fake GPS apps detected")
    return false
}
