package com.example.memorizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.memorizer.ui.MemorizerApp
import com.example.memorizer.ui.theme.AppBackground
import com.example.memorizer.ui.theme.MemorizerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MemorizerTheme {
                AppBackground {
                    MemorizerApp()
                }
            }
        }
    }
}
