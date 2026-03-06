package com.constatvalidator.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.constatvalidator.ui.navigation.AppNavigation
import com.constatvalidator.ui.theme.ConstatValidatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConstatValidatorTheme {
                AppNavigation()
            }
        }
    }
}
