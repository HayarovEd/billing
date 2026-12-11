package com.kvadroks.billing

import android.app.Application
import androidx.work.Configuration
import com.kvadroks.download_install.model.UpdateConfig
import com.kvadroks.download_install.refresher.Refresher
import com.kvadroks.billing.di.baseModule
import com.kvadroks.billing.di.downloadUpdateModule
import com.kvadroks.billing.di.repoModule
import com.kvadroks.billing.di.viewModelModule
import com.kvadroks.chat.data.repository.PushInitializer
import com.kvadroks.chat.di.repoChatModule
import com.kvadroks.chat.di.viewModelChatModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class BillingApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration =
        Configuration.Builder()
            .setWorkerFactory(KoinWorkerFactory())
            .build()

    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidLogger()
            androidContext(this@BillingApp)
            modules(
                baseModule,
                viewModelModule,
                repoModule,
                downloadUpdateModule,
                viewModelChatModule,
                repoChatModule
            )
            workManagerFactory()
        }.koin

        val refresher: Refresher = koin.get()
        val updateConfig: UpdateConfig = koin.get()
        refresher.schedulePeriodicUpdateCheck(updateConfig)
        refresher.checkUpdatesInBackground(updateConfig, forceNotify = false)

        PushInitializer.init(applicationContext)
    }
}