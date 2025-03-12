package com.arafinsandbox.e_presensikotasolok.ui.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.UserDataFromResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(LocalContext.current)),
    navController: NavController // For navigation to the login screen
) {
    val profileState by profileViewModel.profileState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        profileViewModel.fetchUserProfile()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) }
    ) { paddingValues ->
        when (profileState) {
            is ProfileState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is ProfileState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = (profileState as ProfileState.Error).message,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { profileViewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is ProfileState.Success -> {
                val data = (profileState as ProfileState.Success).data
                if (data != null) {
                    ProfileContent(
                        modifier = Modifier.padding(paddingValues),
                        data = data,
                        onLeavesClick = {
                            navController.navigate("leave")
                        },
                        onLogoutClick = { showLogoutDialog = true } // Show confirmation dialog
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No profile data available.")
                    }
                }
            }
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Logout") },
                text = { Text("Apakah Anda yakin ingin logout dari aplikasi?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            profileViewModel.logout(
                                onLogoutSuccess = {
                                    // Clear the entire back stack and navigate to the login screen
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true } // Clears all back stack entries
                                    }
                                },
                                onLogoutError = { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    ) {
                        Text("Logout")
                    }

                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}



@Composable
fun ProfileContent(
    modifier: Modifier = Modifier,
    data: UserDataFromResponse,
    onLeavesClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Picture
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("https://eattend-thesis.site/storage/${data.userPhotoUrl}") // Replace 127.0.0.1 with 10.0.2.2, change with live web
                .build(),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // User Details
        Text("${data.userFirstName ?: ""} ${data.userLastName ?: ""}", style = MaterialTheme.typography.headlineMedium)
        Text("NIP: ${data.userNip ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Jabatan: ${data.jobTitle?.jobTitleName ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
        Text("Unit Kerja: ${data.workUnits?.workUnitName ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(32.dp))

        // Menu List
        ProfileMenu(
            items = listOf(
                ProfileMenuItem("Data dan Pengajuan Cuti", Icons.Default.AccountBox, onLeavesClick),
                ProfileMenuItem("Logout", Icons.Default.ExitToApp, onLogoutClick)
            )
        )
    }
}

@Composable
fun ProfileMenu(items: List<ProfileMenuItem>) {
    Column {
        items.forEach { item ->
            ProfileMenuItemRow(
                label = item.label,
                icon = item.icon,
                onClick = item.onClick
            )
            Divider() // Add a divider between menu items
        }
    }
}

@Composable
fun ProfileMenuItemRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

data class ProfileMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

