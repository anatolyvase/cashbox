package com.fichadorada.cashbox.feature.auth.ui

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Localized(language = state.language, context = LocalContext.current) {
            ConstraintLayout(Modifier.fillMaxWidth()) {
                val (title, dropdown) = createRefs()

                LanguageDropdown(
                    selected = state.language,
                    onSelect = onLanguageChange,
                    modifier = Modifier.constrainAs(dropdown) {
                        top.linkTo(parent.top)
                        end.linkTo(parent.end)
                    }
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.constrainAs(title) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                        end.linkTo(dropdown.start, margin = 12.dp)
                        width = Dimension.fillToConstraints
                    }
                ) {
                    Text("Smart cashier".uppercase(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.sign_in_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            FormTextField(
                label = stringResource(R.string.login),
                value = state.login,
                onValueChange = onLoginChange,
                errors = state.loginErrors
            )
            FormTextField(
                isPassword = true,
                label = stringResource(R.string.password),
                value = state.password,
                onValueChange = onPasswordChange,
                errors = state.passwordErrors
            )

            val locale = LocalConfiguration.current.let {
                if (Build.VERSION.SDK_INT >= 24) it.locales[0] else @Suppress("DEPRECATION") it.locale
            }

            Button(
                enabled = !state.isSubmitting,
                onClick = onSubmit,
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