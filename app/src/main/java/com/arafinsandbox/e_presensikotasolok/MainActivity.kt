package com.arafinsandbox.e_presensikotasolok

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.arafinsandbox.e_presensikotasolok.data.room_database.AppUserTokenDatabase
import com.example.compose.EPresensiKotaSolokTheme

class MainActivity : ComponentActivity() {

    val db = Room.databaseBuilder(
        applicationContext,
        AppUserTokenDatabase::class.java, "user-token-store-db141101-kzcxj13840"
    ).build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EPresensiKotaSolokTheme {
                // A surface container using the 'background' color from the theme
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    Greeting("Android")
//                }
//                EPresensiKotaSolokTheme()
                EPresensiKotaSolokTheme {
                    AppNavigation()
                }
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