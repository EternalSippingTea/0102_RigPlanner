package com.example.rigplanner_finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rigplanner_finalproject.ui.theme.RigPlannerFinalProjectTheme
import com.example.rigplanner_finalproject.uicontroller.RigPlannerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RigPlannerFinalProjectTheme {
                RigPlannerApp()
            }
        }
    }
}
