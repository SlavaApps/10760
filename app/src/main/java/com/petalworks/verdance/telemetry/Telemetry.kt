package com.petalworks.verdance.telemetry

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * One wrapper around Analytics + Crashlytics — screens never call the Firebase SDKs directly.
 * Every call is [runCatching]-wrapped: telemetry must never be the reason the game crashes.
 */
object Telemetry {
    private var analytics: FirebaseAnalytics? = null

    fun init(context: Context, appVersion: String) {
        analytics = runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
        runCatching {
            FirebaseCrashlytics.getInstance().apply {
                setCrashlyticsCollectionEnabled(true)
                setCustomKey("app_version", appVersion)
            }
        }
    }

    fun log(message: String) = runCatching { FirebaseCrashlytics.getInstance().log(message) }.let {}

    fun event(name: String, vararg params: Pair<String, Any>) {
        runCatching {
            analytics?.logEvent(name, Bundle().apply {
                params.forEach { (k, v) ->
                    when (v) {
                        is Int -> putLong(k, v.toLong())
                        is Long -> putLong(k, v)
                        is Double -> putDouble(k, v)
                        is Float -> putDouble(k, v.toDouble())
                        else -> putString(k, v.toString())
                    }
                }
            })
        }
    }

    fun nonFatal(t: Throwable) = runCatching { FirebaseCrashlytics.getInstance().recordException(t) }.let {}
}
