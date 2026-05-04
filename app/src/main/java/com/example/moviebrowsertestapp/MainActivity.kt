package com.example.moviebrowsertestapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.moviebrowsertestapp.presentation.navigation.AppNavigation
import com.example.moviebrowsertestapp.ui.theme.MovieBrowserTestAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieBrowserTestAppTheme {
                AppNavigation()
            }
        }
    }
}
