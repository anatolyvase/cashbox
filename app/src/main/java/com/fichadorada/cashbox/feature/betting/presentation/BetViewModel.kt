package com.fichadorada.cashbox.feature.betting.presentation

import RaceOddsResponse
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.qr.utils.QRCodeUtils
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.BillInfo
import com.fichadorada.cashbox.utils.SessionStore
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.round

data class BetWithValue(
    val label: String,
    var multiplier: Number,
    var value: Double,
    val mode: BetMode
)

class BetViewModel(private val api: CashierApi) : ViewModel() {
    private val _printJobs = MutableSharedFlow<String>()
    val printJobs = _printJobs.asSharedFlow()

    private val style = """        
            <style>
                @page {
                    size: auto; 
                    margin: 0; 
                    padding: 0;
                }
            </style>
        """

    data class State(
        val isLoading: Boolean = true,
        val info: BillInfo = BillInfo(minValue = 0.5, maxValue = 0.5),
        val odds: RaceOddsResponse? = null,
        val qrData: QRCodeUtils.Data? = null,
        val isClosed: Boolean = false,
        val selected: List<BetWithValue> = emptyList(),
        val isBetPending: Boolean = false,
        var amount: Number = 0,
        var isDivide: Boolean = true,
        val manualValues: Map<String, Double> = emptyMap(),
        val error: String? = null,
        val isAuthError: Boolean = false,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    init {
        fetch()
    }

    fun setClosed(value: Boolean) {
        _state.value = state.value.copy(isClosed = value)
    }

    fun setAmount(value: Number) {
        val raw = value.toDouble()
        val n = _state.value.selected.size
        val minPer = _state.value.info.minValue
        val maxPer = _state.value.info.maxValue

        val newAmount = if (_state.value.isDivide && n > 0) {
            val minTotal = minPer * n
            val maxTotal = maxPer * n
            raw.coerceIn(minTotal, maxTotal)
        } else {
            raw.coerceIn(minPer, maxPer)
        }

        _state.value = _state.value.copy(amount = newAmount)
        updateAmountIfDivide()
    }

    fun setDivide(value: Boolean) {
        _state.value = _state.value.copy(isDivide = value)
        updateAmountIfDivide(isDivide = value)
    }

    private fun updateAmountIfDivide(
        isDivide: Boolean = _state.value.isDivide,
        amount: Double = _state.value.amount.toDouble()
    ) {
        if (!isDivide) return
        val n = _state.value.selected.size
        if (n == 0) return

        val minPer = _state.value.info.minValue
        val maxPer = _state.value.info.maxValue

        val minTotal = minPer * n
        val maxTotal = maxPer * n
        val effAmount = amount.coerceIn(minTotal, maxTotal)

        if (effAmount != _state.value.amount) {
            _state.value = _state.value.copy(amount = effAmount)
        }

        val even = effAmount / n

        val per = even.coerceIn(minPer, maxPer)

        val values = splitEvenWithBounds(
            total = effAmount,
            parts = n,
            minPer = minPer,
            maxPer = maxPer
        )

        val updated = _state.value.selected
            .mapIndexed { idx, bet -> bet.copy(value = values[idx]) }

        _state.value = _state.value.copy(selected = updated)
    }

    private fun splitEvenWithBounds(
        total: Double,
        parts: Int,
        minPer: Double,
        maxPer: Double,
        step: Double = 0.01
    ): List<Double> {
        require(parts > 0)
        val base = (total / parts).coerceIn(minPer, maxPer)
        val res = MutableList(parts) { base }

        var remain = total - res.sum()

        if (abs(remain) < 1e-9) {
            return res.map { roundToStep(it, step) }
        }

        val sign = if (remain > 0) 1.0 else -1.0
        val absStep = abs(step)

        var i = 0
        val guard = 100000
        var cnt = 0
        while (abs(remain) >= absStep - 1e-9 && cnt++ < guard) {
            val next = res[i] + sign * absStep
            if (next in minPer - 1e-9..maxPer + 1e-9) {
                res[i] = next
                remain -= sign * absStep
            }
            i = (i + 1) % parts
        }

        if (abs(remain) > 1e-9) {
            for (j in 0 until parts) {
                val nxt = res[j] + remain
                if (nxt in minPer - 1e-9..maxPer + 1e-9) {
                    res[j] = nxt
                    break
                }
            }
        }

        return res.map { roundToStep(it, step) }
    }

    private fun roundToStep(value: Double, step: Double): Double {
        if (step <= 0.0) return value
        val k = (value / step)
        return (round(k) * step)
    }

    fun toggleSelect(bet: Bet, mode: BetMode) {
        val selected = _state.value.selected.toMutableList()
        val currentAmount = _state.value.amount

        val value =
            if (_state.value.isDivide) 0 else currentAmount

        val betWithValue = BetWithValue(bet.label, bet.multiplier, value.toDouble(), mode)
        val exists = selected.find { it -> it.label == bet.label }

        if (exists !== null) {
            selected.remove(exists)
        } else {
            selected.add(betWithValue)
        }

        _state.value = state.value.copy(selected = selected)
        updateAmountIfDivide()
    }

    fun addToSelected(bet: Bet, mode: BetMode) {
        val selected = _state.value.selected.toMutableList()
        val currentAmount = _state.value.amount

        val value =
            if (_state.value.isDivide) 0 else currentAmount

        val betWithValue = BetWithValue(bet.label, bet.multiplier, value.toDouble(), mode)

        selected.add(betWithValue)

        _state.value = state.value.copy(selected = selected)
        updateAmountIfDivide()
    }

    fun fillToAmount(bet: BetWithValue, index: Int? = null) {
        val amount = _state.value.amount.toDouble()
        val updatedList = _state.value.selected.mapIndexed { i, it ->
            if (index == i) {
                it.copy(value = amount)
            } else it
        }

        _state.value = _state.value.copy(selected = updatedList)
    }

    fun clearSelected() {
        _state.value = state.value.copy(selected = emptyList())
    }

    fun removeSelected(bet: BetWithValue) {
        val selected = _state.value.selected.toMutableList()
        selected.remove(bet)
        _state.value = state.value.copy(selected = selected)
        updateAmountIfDivide()
    }

    fun closeQrDialog() {
        _state.value = state.value.copy(qrData = null)
    }

    fun placeBets(publicEvent: String, privateEvent: String, gameId: Int, alias: String = "r13_") {
        _state.value = state.value.copy(isBetPending = true)
        viewModelScope.launch {
            try {
                val info = _state.value.info
                val selected = _state.value.selected
                val bill = info.bill
                val response = api.makeReceipt(
                    gameId = gameId,
                    bill = bill,
                    bets = selected,
                    publicEvent = publicEvent,
                    privateEvent = privateEvent,
                    alias,
                )
                clearSelected()
                if (SessionStore.isGenerateQR()) {
                    _state.value = state.value.copy(
                        qrData = QRCodeUtils.generateData(response.receipt)
                    )
                    return@launch
                }
                if (!SessionStore.isDisablePrint()) {
                    _printJobs.emit(style +  response.html)
                }
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    _state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                Log.e("BET", "Error making bet", t)
            } finally {
                _state.value = state.value.copy(isBetPending = false)
            }
        }
    }

    fun fetch() {
        _state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val info = api.fetchBillInfo()
                _state.value =
                    State(isLoading = false, info = info, error = null, amount = info.minValue)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    _state.value = state.value.copy(
                        isAuthError = true,
                        isLoading = false
                    )
                }
            } catch (t: Throwable) {
                _state.value = State(
                    isLoading = false,
                    info = BillInfo(minValue = 0.5, maxValue = 0.5),
                    error = t.message ?: "Unknown error"
                )
            }
        }
    }

    fun fetchRaceBets(eventId: String) {
        viewModelScope.launch {
            val odds = api.fetchRaceBets(eventId)

            val updatedBets = state.value.selected.map { bet ->
                val newMultiplier = when (val parsed = parseBetLabel(bet.label)) {
                    is ParsedBet.Win -> odds.getWinOdd(parsed.p1)
                    is ParsedBet.Exacta -> odds.getExactaOdd(parsed.p1, parsed.p2)
                    is ParsedBet.Trifecta -> odds.getTrifectaOdd(parsed.p1, parsed.p2, parsed.p3)
                    null -> null
                } ?: 1.0

                bet.copy(multiplier = newMultiplier)
            }

            _state.value = _state.value.copy(
                odds = odds,
                selected = updatedBets
            )
        }
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BetViewModel(api) as T
                }
            }
    }
}

private sealed class ParsedBet {
    data class Win(val p1: Int) : ParsedBet()
    data class Exacta(val p1: Int, val p2: Int) : ParsedBet()
    data class Trifecta(val p1: Int, val p2: Int, val p3: Int) : ParsedBet()
}

private fun parseBetLabel(label: String): ParsedBet? {
    val parts = label.split('_')
    return when (parts.firstOrNull()) {
        "win" -> parts.getOrNull(1)?.toIntOrNull()?.let { ParsedBet.Win(it) }
        "exacta" -> {
            val p1 = parts.getOrNull(1)?.toIntOrNull()
            val p2 = parts.getOrNull(2)?.toIntOrNull()
            if (p1 != null && p2 != null) ParsedBet.Exacta(p1, p2) else null
        }
        "trifecta" -> {
            val p1 = parts.getOrNull(1)?.toIntOrNull()
            val p2 = parts.getOrNull(2)?.toIntOrNull()
            val p3 = parts.getOrNull(3)?.toIntOrNull()
            if (p1 != null && p2 != null && p3 != null) ParsedBet.Trifecta(p1, p2, p3) else null
        }
        else -> null
    }
}
