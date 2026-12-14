package com.example.precarepregrancyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.precarepregrancyai.navigation.PreCareNavGraph
import com.example.precarepregrancyai.ui.theme.PRECAREPREGRANCYAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Screens are designed on light surfaces; follow light theme until dark colours are designed.
            PRECAREPREGRANCYAITheme(darkTheme = false) {
                PreCareNavGraph()
            }
        }
    }
}
