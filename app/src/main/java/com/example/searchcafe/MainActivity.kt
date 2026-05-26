package com.example.searchcafe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.material3.*

import com.yandex.mapkit.MapKitFactory

import com.example.searchcafe.ui.screens.MapScreen
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapKitFactory.setApiKey("6ca7e5f8-8d77-4cc1-b4ed-545984c1c7fb")
        MapKitFactory.initialize(this)

        setContent {
            MaterialTheme {
                MapScreen()
            }
        }
    }
    override fun onStart() {
        super.onStart()

        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        MapKitFactory.getInstance().onStop()

        super.onStop()
    }
}