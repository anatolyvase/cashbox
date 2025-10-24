package com.fichadorada.cashbox.feature.auth.ui

import android.os.Build
import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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
    state: SignInViewModel.State,
    onLanguageChange: (Language) -> Unit,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    isUpdating: Boolean = false,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Localized(language = state.language, context = LocalContext.current) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        "Smart cashier".uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.sign_in_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                LanguageDropdown(
                    selected = state.language,
                    onSelect = onLanguageChange,
                )
            }

            FormTextField(
                label = stringResource(R.string.login),
                value = state.login,
                onValueChange = onLoginChange,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                    }),
                errors = state.loginErrors
            )
            FormTextField(
                isPassword = true,
                label = stringResource(R.string.password),
                value = state.password,
                onValueChange = onPasswordChange,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                    }),
                errors = state.passwordErrors
            )

            Button(
                enabled = !state.isSubmitting && !isUpdating,
                onClick = {
                    keyboardController?.hide();
                    onSubmit()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = stringResource(R.string.sign_in),
                    style = MaterialTheme.typography.titleMedium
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