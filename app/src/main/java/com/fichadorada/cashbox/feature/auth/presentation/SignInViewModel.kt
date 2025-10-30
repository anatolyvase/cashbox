package com.fichadorada.cashbox.feature.auth.presentation

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.api.AuthApi
import com.fichadorada.cashbox.models.Language
import com.fichadorada.cashbox.models.User
import com.fichadorada.cashbox.utils.MoneyFormatter
import com.fichadorada.cashbox.utils.SessionStore
import com.fichadorada.cashbox.utils.SettingsStore
import com.fichadorada.cashbox.utils.setAppLocale
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignInViewModel(private val repo: AuthApi = AuthApi(), private val settings: SettingsStore) :
    ViewModel() {

    data class State(
        val login: String = "",
        val loginErrors: List<Int> = emptyList(),
        val password: String = "",
        val passwordErrors: List<Int> = emptyList(),
        val language: Language = Language.EN,
        val isSubmitting: Boolean = false
    )

    init {
        viewModelScope.launch {
            settings.languageFlow.firstOrNull()?.let { saved ->
                setAppLocale(saved)
                _state.update { it.copy(language = Language.valueOf(saved.uppercase())) }
            }

            settings.userFlow.firstOrNull()?.let { saved ->
                _state.update { it.copy(login = saved.login, password = saved.password) }
            }
        }
    }


    sealed interface Event {
        data object SubmitSuccess : Event
        data class SubmitFailure(@param: StringRes val messageRes: Int) : Event
    }

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()


    private val _events = Channel<Event>(capacity = Channel.BUFFERED)
    val events: Flow<Event> = _events.receiveAsFlow()

    fun updateLanguage(value: Language) {
        viewModelScope.launch {
            settings.setLanguage(value.code)
            setAppLocale(value.code)
        }
        _state.update { it.copy(language = value) }
    }

    fun updateLogin(value: String) {
        val errors = validateLogin(value)
        _state.update { it.copy(login = value, loginErrors = errors) }
    }

    fun updatePassword(value: String) {
        val errors = validatePassword(value)
        _state.update { it.copy(password = value, passwordErrors = errors) }
    }

    fun submit() {
        val s = _state.value
        val loginErrors = validateLogin(s.login)
        val passwordErrors = validatePassword(s.password)

        if (loginErrors.isNotEmpty() || passwordErrors.isNotEmpty()) {
            _state.update { it.copy(loginErrors = loginErrors, passwordErrors = passwordErrors) }
            return
        }


        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            try {
                val response = repo.signIn(User(s.login.trim(), s.password.trim()), s.language.code)
                settings.setLanguage(s.language.code)
                settings.setUser(User(s.login.trim(), s.password.trim()))
                Configuration.user = User(response.username, "")

                val billInfo = repo.fetchBillInfo()
                MoneyFormatter.configure(code = billInfo.iso, symbol = billInfo.symbol, precision = billInfo.precision)
                SessionStore.start(billOptions = response.billGroups, timezone = response.timezone)

                setAppLocale(s.language.code)

                _events.send(Event.SubmitSuccess)
            } catch (e: Throwable) {
                Log.e("auth", "submit: ", e)
                _events.send(Event.SubmitFailure(R.string.sign_in_failed))
            } finally {
                _state.update { it.copy(isSubmitting = false) }
            }
        }

    }

    private fun validateLogin(v: String): List<Int> {
        val errs = mutableListOf<Int>()
        if (v.isBlank()) errs += R.string.err_login_required
        return errs
    }

    private fun validatePassword(v: String): List<Int> {
        val errs = mutableListOf<Int>()
        if (v.isBlank()) errs += R.string.err_password_required
        return errs
    }
}