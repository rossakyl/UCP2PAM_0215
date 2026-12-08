package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.navigation.AppNavigation
import com.example.ternakku.network.RetrofitClient
import com.example.ternakku.network.TokenManager
import com.example.ternakku.repository.AuthRepository
import com.example.ternakku.repository.HewanRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.createApiService(tokenManager)
        val authRepository = AuthRepository(apiService, tokenManager)
        val hewanRepository = HewanRepository(apiService)

        setContent {
            TernakKUTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(authRepository)
                )
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModel.Factory(hewanRepository)
                )

                AppNavigation(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}