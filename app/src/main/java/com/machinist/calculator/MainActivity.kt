package com.machinist.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.machinist.calculator.ui.MachinistCalculatorApp
import com.machinist.calculator.ui.theme.MachinistCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MachinistCalculatorTheme {
                MachinistCalculatorApp()
            }
        }
    }
}
