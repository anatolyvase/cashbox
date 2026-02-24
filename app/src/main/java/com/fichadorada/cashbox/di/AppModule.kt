package com.fichadorada.cashbox.di

import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.events.presentation.LastEventsViewModel
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.games.presentation.GamesViewModel
import com.fichadorada.cashbox.feature.games.presentation.PinnedGamesStore
import com.fichadorada.cashbox.feature.games.presentation.UserViewModel
import com.fichadorada.cashbox.feature.receipts.presentation.ReceiptViewModel
import com.fichadorada.cashbox.feature.receipts.presentation.ReceiptsViewModel
import com.fichadorada.cashbox.feature.report.presentation.ReportViewModel
import com.fichadorada.cashbox.feature.tables.data.TablesApi
import com.fichadorada.cashbox.feature.tables.presentation.TablesViewModel
import com.fichadorada.cashbox.http.api.BettingApi
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.GameApi
import com.fichadorada.cashbox.http.api.ReceiptApi
import com.fichadorada.cashbox.utils.SettingsStore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { CashierApi() }
    single { GameApi() }
    single { ReceiptApi() }
    single { BettingApi() }
    single { TablesApi() }

    single { PinnedGamesStore(get()) }
    single { SettingsStore(get()) }

    viewModel { GamesViewModel(get(), get()) }
    viewModel { GameViewModel(get(), get()) }
    viewModel { UserViewModel(get()) }
    viewModel { ReportViewModel(get()) }
    viewModel { (receiptApi: ReceiptApi) -> ReceiptViewModel(receiptApi) } // Если нужно передавать специфичный API, но обычно берем из get()
    viewModel { ReceiptViewModel(get()) }
    viewModel { ReceiptsViewModel(get()) }
    viewModel { BetViewModel(get(), get()) }
    viewModel { LastEventsViewModel(get()) }
    viewModel { TablesViewModel(get(), get()) }
}
