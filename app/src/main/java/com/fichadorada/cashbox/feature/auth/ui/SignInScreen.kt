package com.fichadorada.cashbox.feature.auth.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.auth.presentation.SignInViewModel
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@Composable
fun SignInScreen(
    vm: SignInViewModel = viewModel(),
    onSignedIn: () -> Unit = {}
) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is SignInViewModel.Event.SubmitSuccess -> {
                    Toast.makeText(context, "Login OK!", Toast.LENGTH_SHORT).show()
                    onSignedIn()
                }

                is SignInViewModel.Event.SubmitFailure ->
                    Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomAppBar(containerColor = MaterialTheme.colorScheme.background) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        "v0.0.1b",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) { inner ->
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                SignInForm(
                    state = state,
                    onLanguageChange = vm::updateLanguage,
                    onLoginChange = vm::updateLogin,
                    onPasswordChange = vm::updatePassword,
                    onSubmit = vm::submit
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    CashboxTheme {
        SignInScreen()
    }
}