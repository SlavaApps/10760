package com.petalworks.verdance

import android.app.Application
import com.onesignal.OneSignal
import com.petalworks.verdance.attribution.cfd

/**
 * OneSignal must be initialized here, as early as possible — before any Activity exists —
 * so its activity-lifecycle tracking correctly captures the first foreground Activity.
 * Initializing it later (e.g. from a Composable effect, after MainActivity has already
 * resumed) means OneSignal misses that first callback and can never attach its native
 * permission-request dialog to a host Activity.
 */
class VerdanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        OneSignal.initWithContext(this, cfd)
    }
}
