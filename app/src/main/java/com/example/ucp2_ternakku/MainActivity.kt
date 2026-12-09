package com.example.ucp2_ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2_ternakku.navigation.TernakNavGraph
import com.example.ucp2_ternakku.ui.theme.UCP2_TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TernakApplication).container
        setContent {
            UCP2_TernakKUTheme {
                TernakNavGraph(container = container)
            }
        }
    }
}
