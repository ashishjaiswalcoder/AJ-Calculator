package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize the Room database
        val database = CalculatorDatabase.getDatabase(this)
        
        // 2. Setup repositories
        val repository = CalculatorRepository(database.historyDao())
        
        // 3. Setup our primary ViewModel
        val factory = CalculatorViewModelFactory(repository, applicationContext)
        val viewModel = ViewModelProvider(this, factory)[CalculatorViewModel::class.java]

        // 4. Force Edge-to-Edge full bleed immersive drawing
        enableEdgeToEdge()

        // 5. Mount the main Screen
        setContent {
            CalculatorScreen(viewModel = viewModel)
        }
    }
}
