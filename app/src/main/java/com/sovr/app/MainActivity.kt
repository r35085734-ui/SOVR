package com.sovr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.sovr.app.ui.navigation.SovrApp
import com.sovr.app.ui.theme.SovrTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SovrTheme {
                SovrApp()
            }
        }
        // Re-assert scheduled alarms on every app start.
        lifecycleScope.launch { (application as SovrApp).scheduler.rescheduleAll() }
    }
}
