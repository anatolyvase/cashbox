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
import com.fichadorada.cashbox.utils.currentHour
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.round

data class BetWithValue(
    val id: String = UUID.randomUUID().toString(),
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
        var isDivide: Boolean = false,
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

    fun setAmount(value: Number, safe: Boolean = true) {
        val raw = value.toDouble()
        val n = _state.value.selected.size
        val minPer = _state.value.info.minValue
        val maxPer = _state.value.info.maxValue

        val newAmount = if (!safe) {
            raw
        } else {
            if (_state.value.isDivide && n > 0) {
                val minTotal = minPer * n
                val maxTotal = maxPer * n
                raw.coerceIn(minTotal, maxTotal)
            } else {
                raw.coerceIn(minPer, maxPer)
            }
        }

        _state.value = _state.value.copy(amount = newAmount)
        updateAmountIfDivide()
    }

    fun setDivide(value: Boolean) {
        _state.value = _state.value.copy(isDivide = value)
        updateAmountIfDivide(isDivide = value)
    }

    private fun updateAmountIfDivide(
        isDivide: Boolean? = null,
        amount: Double? = null
    ) {
        _state.update { current ->
            val divide = isDivide ?: current.isDivide
            if (!divide) return@update current

            val n = current.selected.size
            if (n == 0) return@update current

            val minPer = current.info.minValue
            val maxPer = current.info.maxValue

            val minTotal = minPer * n
            val maxTotal = maxPer * n

            val inputAmount = amount ?: current.amount.toDouble()
            val effAmount = inputAmount.coerceIn(minTotal, maxTotal)

            val values = splitEvenWithBounds(
                total = effAmount,
                parts = n,
                minPer = minPer,
                maxPer = maxPer
            )

            val updatedSelected = current.selected
                .mapIndexed { idx, bet -> bet.copy(value = values[idx]) }

            if (effAmount == current.amount && updatedSelected == current.selected) {
                current
            } else {
                current.copy(
                    amount = effAmount,
                    selected = updatedSelected
                )
            }
        }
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
        val rawAmount = _state.value.amount.toDouble()

        _state.update { current ->
            val keyExists =
                current.selected.firstOrNull { it.label == bet.label && it.mode == mode }

            val newSelected =
                if (keyExists != null) {
                    current.selected.filterNot { it.id == keyExists.id }
                } else {
                    val initialValue = if (current.isDivide) 0.0 else rawAmount
                    current.selected + BetWithValue(
                        label = bet.label,
                        multiplier = bet.multiplier.toDouble(),
                        value = initialValue,
                        mode = mode
                    )
                }

            current.copy(selected = newSelected)
        }

        updateAmountIfDivide()
    }

    fun addToSelected(bet: Bet, mode: BetMode) {
        val selected = _state.value.selected.toMutableList()
        val currentAmount = _state.value.amount

        val value =
            if (_state.value.isDivide) 0 else currentAmount

        val betWithValue = BetWithValue(
            label = bet.label,
            multiplier = bet.multiplier,
            value = value.toDouble(),
            mode = mode
        )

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

    fun fillAllToAmount() {
        val amount = _state.value.amount.toDouble()
        _state.update { current ->
            val selected = current.selected
                .map { it.copy(value = amount) }
            current.copy(selected = selected)
        }
    }

    fun removeSelected(index: Int) {
        _state.update { current ->
            if (index !in current.selected.indices) return@update current

            val newSelected = current.selected.toMutableList().apply {
                removeAt(index)
            }

            current.copy(selected = newSelected)
        }

        updateAmountIfDivide()
    }

    fun closeQrDialog() {
        _state.value = state.value.copy(qrData = null)
    }

    sealed interface PlaceBetsResult {
        data object SuccessPrintedOrQueued : PlaceBetsResult
        data object SuccessQrShown : PlaceBetsResult

        data object AuthError : PlaceBetsResult
        data object NetworkError : PlaceBetsResult
        data object Timeout : PlaceBetsResult

        data class ValidationError(val message: String) : PlaceBetsResult
        data class HttpError(val code: Int, val message: String) : PlaceBetsResult
        data class Unknown(val throwable: Throwable? = null) : PlaceBetsResult
    }

    suspend fun placeBets(
        publicEvent: String,
        privateEvent: String,
        gameId: Int,
        alias: String = "r13_",
    ): PlaceBetsResult {
        _state.update { it.copy(isBetPending = true) }
        return try {
            val st = _state.value

            if (st.selected.isEmpty()) return PlaceBetsResult.ValidationError("Bets is empty")

            val response = api.makeReceipt(
                gameId = gameId,
                bill = st.info.bill,
                bets = st.selected,
                publicEvent = publicEvent,
                privateEvent = privateEvent,
                alias = alias,
            )

            Log.d("BET", response.toString())

            if (response.receipt == null) {
                return PlaceBetsResult.ValidationError(response.message ?: "Unknown error")
            }

            clearSelected()

            if (SessionStore.isGenerateQR()) {
                _state.update { it.copy(qrData = QRCodeUtils.generateData(response.receipt)) }
                PlaceBetsResult.SuccessQrShown
            } else {
                if (!SessionStore.isDisablePrint()) _printJobs.emit(style + response.html)
                PlaceBetsResult.SuccessPrintedOrQueued
            }
        } catch (e: ClientRequestException) {
            when (val code = e.response.status.value) {
                401, 403 -> {
                    _state.update { it.copy(isAuthError = true) }
                    PlaceBetsResult.AuthError
                }

                422 -> PlaceBetsResult.ValidationError(e.response.bodyAsText())
                else -> PlaceBetsResult.HttpError(code, "HTTP Error")
            }
        } catch (e: io.ktor.utils.io.errors.IOException) {
            Log.e("BET", "unable to bet", e)
            PlaceBetsResult.NetworkError
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            PlaceBetsResult.Timeout
        } catch (t: Throwable) {
            PlaceBetsResult.Unknown(t)
        } finally {
            _state.update { it.copy(isBetPending = false) }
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

    fun updateMultipliers(multipliers: Map<String, Double>) {
        val updatedBets = state.value.selected.map { bet ->
            val newMultiplier = multipliers[bet.label] ?: 1.0
            bet.copy(multiplier = newMultiplier)
        }

        _state.value = state.value.copy(
            selected = updatedBets
        )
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
