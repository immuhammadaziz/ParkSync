package com.example.parksync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.parksync.ui.navigation.ParkSyncNavGraph
import com.example.parksync.ui.theme.ParkSyncTheme
import com.example.parksync.util.AppCheckInitializer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCheckInitializer.initialize(this)
        enableEdgeToEdge()
        setContent {
            ParkSyncTheme {
                ParkSyncNavGraph()
            }
        }
    }
}
