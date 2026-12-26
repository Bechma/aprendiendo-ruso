package com.bechma.aprendiendoruso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bechma.aprendiendoruso.ui.AprendiendoRusoApp
import com.bechma.aprendiendoruso.ui.theme.AprendiendoRusoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AprendiendoRusoTheme {
                AprendiendoRusoApp()
            }
        }
    }
}
