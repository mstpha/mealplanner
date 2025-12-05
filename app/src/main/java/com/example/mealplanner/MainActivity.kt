package com.example.mealplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mealplanner.navigation.NavGraph
import com.example.mealplanner.ui.theme.MealplannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MealplannerTheme {
                NavGraph()
            }
        }
    }
}