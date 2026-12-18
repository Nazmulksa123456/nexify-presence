package com.nexify.presence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.nexify.presence.feature.home.HomeScreen
import com.nexify.presence.ui.theme.NexifyTheme
import com.nexify.presence.ui.theme.PresenceColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NexifyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PresenceColors.background,
                ) {
                    HomeScreen()
                }
            }
        }
    }
}
