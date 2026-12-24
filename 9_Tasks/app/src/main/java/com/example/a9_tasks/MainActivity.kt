package com.example.a9_tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a9_tasks.ui.TasksApp
import com.example.a9_tasks.ui.theme._9_TasksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _9_TasksTheme {
                TasksApp()
            }
        }
    }
}
