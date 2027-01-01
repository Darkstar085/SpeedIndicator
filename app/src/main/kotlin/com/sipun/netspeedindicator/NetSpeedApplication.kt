package com.sipun.netspeedindicator

import android.app.Application
import androidx.work.Configuration
import com.sipun.netspeedindicator.core.update.UpdateManager
import com.sipun.netspeedindicator.core.update.UpdateNotificationHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NetSpeedApplication : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setJobSchedulerJobIdRange(10_000, 20_000)
            .build()

    override fun onCreate() {
        super.onCreate()
        UpdateNotificationHelper.createChannel(this)
        UpdateManager.enqueuePeriodicCheck(this)
    }
}
