package com.fichadorada.cashbox.feature.auth.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.BuildConfig
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.auth.presentation.SignInViewModel
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    vm: SignInViewModel = viewModel(),
    isUpdating: Boolean = false,
    installing: Boolean = false,
    status: String = "",
    progress: Float = 0f,
    onSignedIn: () -> Unit = {}
) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()

    val config = LocalWindowInfo.current.containerSize
    val logoVisible = config.height > 1280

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

    Scaffold() { inner ->
        Column(Modifier.padding(inner), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (isUpdating) {
                UpdateBanner(
                    installing = installing,
                    status = status,
                    progress = progress
                )
            }
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                    modifier = Modifier
                        .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
                ) {
                    AppLogo()

                    SignInForm(
                        isUpdating = isUpdating,
                        state = state,
                        onLanguageChange = vm::updateLanguage,
                        onLoginChange = vm::updateLogin,
                        onPasswordChange = vm::updatePassword,
                        onSubmit = vm::submit
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    "v${BuildConfig.VERSION_NAME}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun UpdateBanner(
    installing: Boolean,
    status: String,
    progress: Float
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (installing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = status.ifBlank { "Installing update…" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.weight(1f),
                    trackColor = MaterialTheme.colorScheme.background,
                    progress = { progress.coerceIn(0f, 1f) }
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (status.isNotBlank()) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AppLogo() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.app_logo),
                tint = MaterialTheme.colorScheme.onBackground,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
            )
            Column() {
                Text("SMART", style = MaterialTheme.typography.titleLarge)
                Text("CASHIER")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    CashboxTheme {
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
                            "v${BuildConfig.VERSION_NAME}",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        ) { inner ->
            Box(Modifier.padding(inner)) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(48.dp),
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                    ) {
                        AppLogo()

                        SignInForm(
                            isUpdating = false,
                            state = SignInViewModel.State(),
                            onLanguageChange = {},
                            onLoginChange = {},
                            onPasswordChange = {},
                            onSubmit = {}
                        )
                    }
                }
            }
        }
    }
}