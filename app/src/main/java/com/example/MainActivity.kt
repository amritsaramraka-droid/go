package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.data.NovyraRepository
import com.example.ui.NovyraMainScreen
import com.example.ui.theme.NovyraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by NovyraRepository.isDarkTheme.collectAsState()
            NovyraTheme(darkTheme = isDarkTheme) {
                NovyraMainScreen()
            }
        }
    }
}
