package com.example.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.holocron.ui.navigation.HolocronNavHost
import com.example.holocron.ui.theme.HolocronTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HolocronTheme {
                HolocronNavHost()
            }
        }
    }
}
