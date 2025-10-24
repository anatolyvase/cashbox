package com.fichadorada.cashbox.utils

import com.fichadorada.cashbox.models.SessionOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object SessionStore {
    private val _options = MutableStateFlow<SessionOptions?>(null)
    val options: StateFlow<SessionOptions?> = _options

    fun start(
        billOptions: List<String> = emptyList(),
        timezone: String = "UTC-5"
    ) {
        _options.value = SessionOptions(
            billOptions = billOptions,
            timezone = timezone
        )
    }

    fun isDisablePrint() = _options.value?.billOptions?.contains("bill_disable_print_receipt") == true
    fun isGenerateQR() = _options.value?.billOptions?.contains("bill_gen_qr") == true

    fun update(transform: (SessionOptions) -> SessionOptions) {
        _options.value = _options.value?.let(transform)
    }

    fun setTimezone(timezone: String) =
        update { it.copy(timezone = timezone) }

    fun setBillOptions(options: List<String>) =
        update { it.copy(billOptions = options) }

    fun clear() {
        _options.value = null
    }
}