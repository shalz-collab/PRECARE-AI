package com.example.precarepregrancyai

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.precarepregrancyai.navigation.PreCareNavGraph
import com.example.precarepregrancyai.network.RetrofitClient
import com.example.precarepregrancyai.ui.theme.PRECAREPREGRANCYAITheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.checkHealth()

                if (response.isSuccessful) {
                    val result = response.body()?.string()
                    Log.d("PRECARE_API", "Backend Connected: $result")
                } else {
                    Log.e("PRECARE_API", "API Error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("PRECARE_API", "Connection Failed: ${e.message}")
            }
        }

        setContent {
            PRECAREPREGRANCYAITheme {
                PreCareNavGraph()
            }
        }
    }
}
