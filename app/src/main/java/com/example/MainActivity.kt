package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.AppNavigation
import com.example.ui.theme.K3Theme
import com.example.util.SafetyAlertNotifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SafetyAlertNotifier.ensureChannel(this)
        setContent {
            K3Theme {
                AppNavigation()
            }
        }
    }
}
