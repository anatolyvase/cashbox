package com.fichadorada.cashbox.feature.auth.ui

import android.os.Build
import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.auth.presentation.SignInViewModel
import com.fichadorada.cashbox.feature.auth.ui.components.FormTextField
import com.fichadorada.cashbox.feature.auth.ui.components.LanguageDropdown
import com.fichadorada.cashbox.feature.auth.ui.util.Localized
import com.fichadorada.cashbox.models.Language
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@Composable
fun SignInForm(
    modifier: Modifier = Modifier,
    state: SignInViewModel.State,
    onLanguageChange: (Language) -> Unit,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    isUpdating: Boolean = false,
    onSubmit: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Localized(language = state.language, context = LocalContext.current) {
        Column(
            modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {

            Column(
                Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {


                Text(
                    stringResource(R.string.localization),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LanguageDropdown(
                    modifier = Modifier.fillMaxWidth(),
                    selected = state.language,
                    onSelect = onLanguageChange,
                )

                FormTextField(
                    label = stringResource(R.string.login),
                    value = state.login,
                    onValueChange = onLoginChange,
                    placeholder = stringResource(R.string.login),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { /* пусть фокус перейдёт сам внутри FormTextField */ }
                    ),
                    errors = state.loginErrors
                )

                FormTextField(
                    label = stringResource(R.string.password),
                    isPassword = true,
                    value = state.password,
                    placeholder = stringResource(R.string.password),
                    onValueChange = onPasswordChange,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Password
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            onSubmit()
                        }
                    ),
                    errors = state.passwordErrors
                )

                // Primary action
                val pending = state.isSubmitting || isUpdating

                Spacer(Modifier.height(4.dp))

                Button(
                    enabled = !pending,
                    onClick = {
                        keyboardController?.hide()
                        onSubmit()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (pending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        Text(
                            text = stringResource(R.string.sign_in),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    CashboxTheme {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.Center
        ) {
            SignInForm(
                state = SignInViewModel.State(),
                onLanguageChange = {},
                onLoginChange = {},
                onPasswordChange = {},
                onSubmit = {}
            )
        }
    }
}