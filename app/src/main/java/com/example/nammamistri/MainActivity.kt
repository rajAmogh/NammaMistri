package com.example.nammamistri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nammamistri.ui.navigation.NammaMistriNavigation
import com.example.nammamistri.ui.theme.NammaMistriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaMistriTheme {
                NammaMistriNavigation()
            }
        }
    }
}