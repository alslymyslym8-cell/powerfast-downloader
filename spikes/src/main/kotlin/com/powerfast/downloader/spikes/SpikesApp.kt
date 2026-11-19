package com.powerfast.downloader.spikes

import android.app.Application
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.Notifications

class SpikesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.ensureChannel(this)
        if (!isWorkerProcess()) EventLog(this, "app").log("process start (main)")
    }

    private fun isWorkerProcess(): Boolean =
        if (android.os.Build.VERSION.SDK_INT >= 28) Application.getProcessName().endsWith(":s2worker") else false
}
