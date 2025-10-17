package com.fichadorada.cashbox.http

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object NetworkStatus {
    private val _unstable = MutableStateFlow(false)
    val unstable = _unstable.asStateFlow()

    fun setUnstable(value: Boolean) {
        _unstable.value = value
    }
}