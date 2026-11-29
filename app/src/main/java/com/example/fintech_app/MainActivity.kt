package com.example.fintech_app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.ui.theme.Fintech_appTheme
import com.example.fintech_app.viewmodel.HomeViewModel
import com.example.fintech_app.viewmodel.LoginViewModel
import com.example.fintech_app.viewmodel.RegisterViewModel
import com.example.fintech_app.viewmodel.TransactionHistoryViewModel
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.State
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Fintech_appTheme {
            }
        }
    }
}

