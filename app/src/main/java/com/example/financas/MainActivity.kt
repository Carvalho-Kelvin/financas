package com.example.financas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.financas.ui.theme.FinancasTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.financas.ui.theme.FinancasTheme
import com.example.financas.ui.screens.MainScreen
import com.example.financas.ui.FinanceViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import com.example.financas.domain.FinanceRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinancasTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val app = application as FinancasApplication
                    val viewModel: FinanceViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return FinanceViewModel(app.repository) as T
                            }
                        }
                    )
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
