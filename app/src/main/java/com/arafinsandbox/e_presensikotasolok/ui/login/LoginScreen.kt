package com.arafinsandbox.e_presensikotasolok.ui.login
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arafinsandbox.e_presensikotasolok.R
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel() // Default ViewModel injection
    , navController: NavHostController
) {
    val loginState by loginViewModel.loginState.collectAsState()
    val scope = rememberCoroutineScope()
    var nip by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        when (loginState) {
            is LoginState.Success -> {
//                val user = (loginState as LoginState.Success).data.data?.user
//                LaunchedEffect(Unit) {
//                    snackbarHostState.showSnackbar("Welcome Hello!")
//                }
                // Redirect to the next screen or show user details
            }
            is LoginState.Error -> {
                val errorMessage = (loginState as LoginState.Error).message
                LaunchedEffect(Unit) {
                    if (errorMessage != null) {
                        snackbarHostState.showSnackbar(errorMessage)
                    }
                }
            }
            else -> { /* Handle other states like Idle or Loading */ }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Centered Image
            Image(
                painter = painterResource(id = R.drawable.logo_eattend_round),
                contentDescription = "App Logo",
                modifier = Modifier.size(128.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Headline
            Text("Selamat datang!", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(8.dp))

            // Body Text
            Text("Silahkan login terlebih dahulu", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(16.dp))

            // NIP Field
            OutlinedTextField(
                value = nip,
                onValueChange = { nip = it },
                label = { Text("NIP") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            painter = painterResource(
                                id = if (isPasswordVisible) R.drawable.baseline_visibility_off_24 else R.drawable.baseline_visibility_24
                            ),
                            contentDescription = "Toggle Password Visibility"
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Login Button
            Button(
                onClick = {
                    loginViewModel.login(context, nip, password)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = loginState !is LoginState.Loading
            ) {
                if (loginState is LoginState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text("Login")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Forgot Password Button
//            TextButton(onClick = {
//                navController.navigate("forgot_password_form")
//            }) {
//                Text("Forgot Password?")
//            }
        }

        // Handle Login State
        LaunchedEffect(loginState) {
            when (loginState) {
                is LoginState.Success -> {
//                    snackbarHostState.showSnackbar("Login successful!")
                    // Navigate to MainScreen
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true } // Clear backstack
                    }
                }
                is LoginState.Error -> {
                    (loginState as LoginState.Error).message?.let {
                        snackbarHostState.showSnackbar(it)
                    }
                }
                else -> {}
            }
        }
    }
}
