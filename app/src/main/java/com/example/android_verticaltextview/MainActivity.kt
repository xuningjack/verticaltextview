package com.example.android_verticaltextview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.android_verticaltextview.ui.VerticalTextScreen
import com.example.android_verticaltextview.ui.theme.VerticalTextTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VerticalTextTheme {
                VerticalTextScreen()
            }
        }
    }
}
