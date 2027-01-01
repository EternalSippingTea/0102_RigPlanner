package com.example.rigplanner_finalproject

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rigplanner_finalproject.ui.theme.RigPlannerFinalProjectTheme
import com.example.rigplanner_finalproject.uicontroller.RigPlannerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ikon status bar putih, karena bilah atas selalu berwarna navy
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            RigPlannerFinalProjectTheme {
                RigPlannerApp()
            }
        }
    }
}
