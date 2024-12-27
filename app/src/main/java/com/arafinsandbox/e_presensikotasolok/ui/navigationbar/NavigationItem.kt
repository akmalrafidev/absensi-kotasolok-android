package com.arafinsandbox.e_presensikotasolok.ui.navigationbar

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person

sealed class NavigationItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : NavigationItem("home", Icons.Default.Home, "Home")
    object Attendance : NavigationItem("attendance", Icons.Default.CheckCircle, "Attendance")
    object Profile : NavigationItem("profile", Icons.Default.Person, "Profile")
}
