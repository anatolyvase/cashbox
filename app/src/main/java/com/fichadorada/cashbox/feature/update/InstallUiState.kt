package com.fichadorada.cashbox.feature.update

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.core.content.edit

object InstallUiState {
    private const val PREFS = "updater_install_state"
    private const val KEY_STATE = "state"
    private const val KEY_MSG = "msg"

    enum class State { IDLE, PENDING_USER_ACTION, INSTALLING, SUCCESS, FAILED }

    private val _state = MutableStateFlow(State.IDLE)
    val state: StateFlow<State> = _state

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context) {
        val p = prefs(ctx)
        val s = p.getString(KEY_STATE, State.IDLE.name) ?: State.IDLE.name
        _state.value = runCatching { State.valueOf(s) }.getOrDefault(State.IDLE)
        _message.value = p.getString(KEY_MSG, null)
    }

    fun set(ctx: Context, state: State, msg: String? = null) {
        _state.value = state
        _message.value = msg
        prefs(ctx).edit {
            putString(KEY_STATE, state.name)
                .putString(KEY_MSG, msg)
        }
    }

    fun reset(ctx: Context) = set(ctx, State.IDLE, null)
}