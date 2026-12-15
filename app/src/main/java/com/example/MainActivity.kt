package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.FirebaseClient
import com.example.ui.PaseaCostaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseClient.ensureInitialized(applicationContext)
        enableEdgeToEdge()
        setContent {
            PaseaCostaApp()
        }
    }
}
