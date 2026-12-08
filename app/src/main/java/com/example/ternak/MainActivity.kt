package com.example.ternak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternak.ui.theme.TernakTheme
import com.example.ternak.uicontroller.TernakKUApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TernakKUApp()
                }
            }
        }
    }
}