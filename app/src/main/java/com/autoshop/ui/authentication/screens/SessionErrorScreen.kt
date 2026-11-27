package com.autoshop.ui.authentication.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoshop.repository.AuthError

@Composable
fun SessionErrorScreen(
    error: AuthError,
    onRetry: () -> Unit,
    onSignOut: () -> Unit
) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthErrorText(error = error)
            Button(onClick = onRetry) {
                Text("Thử lại")
            }
            TextButton(onClick = onSignOut) {
                Text("Đăng xuất")
            }
        }
    }
}
