package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.create(tokenManager)
        val repository = TernakRepository(apiService, tokenManager)

        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val authViewModel: AuthViewModel = viewModel(
                        factory = AuthViewModelFactory(repository, tokenManager)
                    )
                    val hewanViewModel: HewanViewModel = viewModel(
                        factory = HewanViewModelFactory(repository)
                    )
                    AppNavHost(authViewModel = authViewModel, hewanViewModel = hewanViewModel)
                }
            }
        }
    }
}