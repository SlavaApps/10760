package com.petalworks.verdance.attribution

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fetches the Google Advertising ID off the main thread — required by the Play Services API. */
internal suspend fun handleGetAaid(context: Context): String? = withContext(Dispatchers.IO) {
    try {
        AdvertisingIdClient.getAdvertisingIdInfo(context).id
    } catch (e: Exception) {
        null
    }
}
