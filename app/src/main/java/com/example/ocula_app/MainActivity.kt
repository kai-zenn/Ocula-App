package com.example.ocula_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.navigation.OculaNavHost
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.ui.theme.OculaAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OculaAppTheme {
                val app = application as OculaApplication
                val authRepository = app.container.authRepository
                val sessionState by authRepository.observeSession()
                    .collectAsStateWithLifecycle(initialValue = SessionState.Restoring)
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    authRepository.restore()
                }

                OculaNavHost(
                    sessionState = sessionState,
                    onRestoreRetry = { scope.launch { authRepository.restore() } },
                    onLogout = { scope.launch { authRepository.logout() } },
                )
            }
        }
    }
}
