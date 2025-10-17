package com.fichadorada.cashbox.feature.auth.presentation

import android.util.Log
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.api.AuthApi
import com.fichadorada.cashbox.models.Language
import com.fichadorada.cashbox.models.User
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignInViewModel(private val repo: AuthApi = AuthApi()) : ViewModel() {

    data class State(
        val login: String = "cajerotestcop",
        val loginErrors: List<Int> = emptyList(),
        val password: String = "cajerotestcop",
        val passwordErrors: List<Int> = emptyList(),
        val language: Language = Language.EN,
        val isSubmitting: Boolean = false
    )


    sealed interface Event {
        data object SubmitSuccess : Event
        data class SubmitFailure(@param: StringRes val messageRes: Int) : Event
    }

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()


    private val _events = Channel<Event>(capacity = Channel.BUFFERED)
    val events: Flow<Event> = _events.receiveAsFlow()

    fun updateLanguage(value: Language) {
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
                val response = repo.signIn(User(s.login, s.password), s.language.code)
                Configuration.user = User(response.username, "")
                Configuration.lang = s.language.code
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