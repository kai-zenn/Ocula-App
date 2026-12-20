package com.example.ocula_app.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.Role
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.model.SignOutReason

enum class GateDestination {
    RESTORING,
    AUTH_ROLE_SELECTION,
    AUTH_UNREACHABLE,
    TEACHER,
    STUDENT,
}

fun resolveGateDestination(sessionState: SessionState): GateDestination = when (sessionState) {
    SessionState.Restoring -> GateDestination.RESTORING
    is SessionState.SignedOut -> GateDestination.AUTH_ROLE_SELECTION
    is SessionState.Unreachable -> GateDestination.AUTH_UNREACHABLE
    is SessionState.SignedIn -> when (sessionState.user.role) {
        Role.TEACHER -> GateDestination.TEACHER
        Role.STUDENT -> GateDestination.STUDENT
    }
}

fun signOutNoticeMessage(reason: SignOutReason): String? = when (reason) {
    SignOutReason.NONE -> null
    SignOutReason.LOGGED_OUT -> "Anda telah keluar dari akun."
    SignOutReason.SESSION_EXPIRED -> "Sesi telah berakhir. Silakan masuk kembali."
    SignOutReason.SESSION_REVOKED -> "Sesi tidak lagi valid. Silakan masuk kembali."
    SignOutReason.ACCOUNT_SUSPENDED -> "Akun ini sedang tidak aktif."
}

@Composable
fun SessionGate(
    sessionState: SessionState,
    onRestoreRetry: () -> Unit,
    content: @Composable (
        destination: GateDestination,
        signOutReason: SignOutReason,
        onRetry: () -> Unit,
    ) -> Unit,
) {
    val destination = resolveGateDestination(sessionState)
    if (destination == GateDestination.RESTORING) {
        RestoringSplash()
        return
    }

    val reason = (sessionState as? SessionState.SignedOut)?.reason ?: SignOutReason.NONE
    content(destination, reason, onRestoreRetry)
}

@Composable
private fun RestoringSplash() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Ocula",
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(16.dp))
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Memeriksa sesi...")
    }
}