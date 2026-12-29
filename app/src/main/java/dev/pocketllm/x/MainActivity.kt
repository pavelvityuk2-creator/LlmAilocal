package dev.pocketllm.x

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import dev.pocketllm.x.ui.PocketApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scheme = darkColorScheme(
            primary = Color(0xFFB7A2FF),
            background = Color(0xFF101116),
            surface = Color(0xFF1A1B23)
        )
        setContent {
            MaterialTheme(colorScheme = scheme) {
                Surface(color = scheme.background) { PocketApp() }
            }
        }
    }
}
