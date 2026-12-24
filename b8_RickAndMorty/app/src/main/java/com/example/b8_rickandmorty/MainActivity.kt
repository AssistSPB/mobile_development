package com.example.b8_rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.b8_rickandmorty.ui.RickAndMortyApp
import com.example.b8_rickandmorty.ui.theme.B8_RickAndMortyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            B8_RickAndMortyTheme {
                RickAndMortyApp()
            }
        }
    }
}
