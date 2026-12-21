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
import com.fichadorada.cashbox.feature.tables.data.repository.TablesRepositoryImpl
import com.fichadorada.cashbox.feature.tables.domain.repository.TablesRepository
import com.fichadorada.cashbox.feature.tables.presentation.TablesViewModel
import com.fichadorada.cashbox.http.api.BettingApi
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.GameApi
import com.fichadorada.cashbox.http.api.ReceiptApi
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // API
    single { CashierApi() }
    single { GameApi() }
    single { ReceiptApi() }
    single { BettingApi() }
    single { TablesApi() }

    // Repositories
    single<TablesRepository> { TablesRepositoryImpl(get()) }

    // Stores/Utils
    single { PinnedGamesStore(androidContext()) }

    // ViewModels
    viewModel { GamesViewModel(get(), get()) }
    viewModel { GameViewModel(get(), get()) }
    viewModel { UserViewModel(get()) }
    viewModel { ReportViewModel(get()) }
    viewModel { ReceiptViewModel(get(), get()) }
    viewModel { ReceiptsViewModel(get()) }
    viewModel { BetViewModel(get(), get()) }
    viewModel { LastEventsViewModel(get()) }
    viewModel { TablesViewModel(get(), get()) }
}
