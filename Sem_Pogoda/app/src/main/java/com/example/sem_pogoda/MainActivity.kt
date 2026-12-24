package com.example.sem_pogoda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sem_pogoda.ui.WeatherApp
import com.example.sem_pogoda.ui.theme.Sem_PogodaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sem_PogodaTheme {
                WeatherApp()
            }
        }
    }
}
