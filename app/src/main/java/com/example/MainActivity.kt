package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.AlKhawajaApp
import com.example.ui.theme.AlKhawajaTheme
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BgRail

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(BgObsidian.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(BgRail.toArgb()),
        )
        setContent {
            AlKhawajaTheme {
                AlKhawajaApp()
            }
        }
    }
}
