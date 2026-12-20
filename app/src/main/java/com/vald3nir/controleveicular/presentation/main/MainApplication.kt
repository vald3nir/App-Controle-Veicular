package com.vald3nir.controleveicular.presentation.main

import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.vald3nir.toolkit.core.baseclasses.BaseApplication
import com.vald3nir.toolkit.core.services.threads.ProfileVerifierLogger
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MainApplication : BaseApplication(), Configuration.Provider {

    @Inject
    lateinit var profileVerifierLogger: ProfileVerifierLogger

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        setStrictModePolicy()
        profileVerifierLogger()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .build()
}
