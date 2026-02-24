package com.fichadorada.cashbox

import android.app.Application
import com.fichadorada.cashbox.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class CashboxApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@CashboxApp)
            modules(appModule)
        }
    }
}
