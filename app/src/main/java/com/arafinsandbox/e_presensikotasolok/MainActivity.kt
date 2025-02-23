package com.arafinsandbox.e_presensikotasolok

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.arafinsandbox.e_presensikotasolok.data.repositories.UserRepository
import com.arafinsandbox.e_presensikotasolok.data.room_database.TokenDatabase
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginViewModel
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.example.compose.EPresensiKotaSolokTheme

class MainActivity : ComponentActivity() {

    private lateinit var loginViewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SharedPreferencesHelper.resetOnFirstLaunch(applicationContext)

        // Initialize Room database
//        val db = Room.databaseBuilder(applicationContext, TokenDatabase::class.java, "user_token_db141101").build()

        // Initialize Repository
//        val userRepository = UserRepository(db.userTokenDao())

        // Manually create ViewModel with repository
        loginViewModel = LoginViewModel()

        setContent {
            EPresensiKotaSolokTheme {
                AppNavigation(loginViewModel)
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hellos $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EPresensiKotaSolokTheme {
        Greeting("Android")
    }
}