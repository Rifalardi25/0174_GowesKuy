package com.example.goweskuy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.example.goweskuy.ui.theme.GowesKuyTheme
import com.example.goweskuy.uicontroller.GowesKuyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GowesKuyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = colorResource(R.color.latar_krem)
                ) {
                    GowesKuyApp(
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}