package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.ui.auth.AuthState
import com.example.parksync.ui.auth.AuthViewModel
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun RecoverScreen(
    authViewModel: AuthViewModel? = null,
    onSendReset: (email: String) -> Unit = {},
    onBack: () -> Unit
) {
    val uiState = authViewModel?.uiState?.collectAsState()?.value
    val isLoading = uiState is AuthState.Loading
    val errorMessage = (uiState as? AuthState.Error)?.message

    var email by remember { mutableStateOf("") }
    var isResetSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Recover Password",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isResetSent)
                    "Password reset link has been sent to $email. Please check your email inbox."
                else
                    "Enter your email address and we'll send you instructions to reset your password.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isResetSent) Color(0xFF146C2E) else Color(0xFF475467)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (!isResetSent) {
                ParkSyncTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        authViewModel?.clearError()
                    },
                    label = "Email Address",
                    placeholder = "name@example.com"
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage,
                        color = Color(0xFFB3261E),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                PrimaryButton(
                    text = if (isLoading) "Sending reset link..." else "Send reset link",
                    enabled = !isLoading && email.isNotBlank(),
                    onClick = {
                        if (authViewModel != null) {
                            authViewModel.sendPasswordReset(email) {
                                isResetSent = true
                            }
                        } else {
                            onSendReset(email)
                            isResetSent = true
                        }
                    }
                )
            } else {
                PrimaryButton(
                    text = "Back to Sign In",
                    onClick = onBack
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
