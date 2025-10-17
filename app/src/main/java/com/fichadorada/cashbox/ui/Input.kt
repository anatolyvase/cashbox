package com.fichadorada.cashbox.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Input(modifier: Modifier = Modifier) {
    TextField(
        state = TextFieldState(),
        modifier = modifier
    )
}