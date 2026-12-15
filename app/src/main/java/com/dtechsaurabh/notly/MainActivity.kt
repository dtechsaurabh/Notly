package com.dtechsaurabh.notly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dtechsaurabh.notly.notifications.NotlyNotifications

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotlyNotifications.ensureChannel(this)
        setContent {
            NotlyApp()
        }
    }
}
