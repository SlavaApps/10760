package com.petalworks.verdance.attribution

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private fun fetchEvent(eventName: String, stamp: String?) {
    fireGet("$fsl$arb?event=$eventName&timestamp_user_id=$stamp")
}

/**
 * Native Chrome Custom Tabs equivalent of the RN pattern's routeSub/TargetChromeTabs.js.
 * Launches the offer URL in a Chrome Custom Tab and relaunches it whenever it stops covering
 * our screen, for any reason (hardware back, the tab's own close/"X" button, or minimizing
 * and returning).
 *
 * CustomTabsIntent.launchUrl() is fire-and-forget — unlike RN's InAppBrowser.open(), it gives
 * no callback/Promise for when the tab closes. The reliable native signal is our own
 * Activity's lifecycle: it only resumes when the Custom Tab is no longer in front, regardless
 * of *why* it went away, so ON_RESUME is what drives the reopen here rather than a single
 * one-shot launch.
 */
@Composable
fun ChromeTabsScreen(
    url: String,
    isFirstVisit: Boolean?,
    timeStamp: String,
    oneSignalPermissionStatus: Boolean,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun openChromeTab() {
        try {
            CustomTabsIntent.Builder()
                .setShowTitle(false)
                .build()
                .launchUrl(context, Uri.parse(url))
        } catch (e: ActivityNotFoundException) {
            // No Chrome / Custom-Tabs-capable browser installed — nothing we can do.
        }
    }

    DisposableEffect(lifecycleOwner, url) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                openChromeTab()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        fetchEvent("webview_open", timeStamp)
    }

    LaunchedEffect(isFirstVisit, oneSignalPermissionStatus) {
        if (isFirstVisit == true && oneSignalPermissionStatus) {
            fetchEvent("push_subscribe", timeStamp)
        }
        if (isFirstVisit == true) {
            fetchEvent("uniq_visit", timeStamp)
        }
    }

    // Swallow back presses that reach this screen (i.e. after the tab has already closed) so
    // they don't fall through and exit the app — ON_RESUME above already handles reopening.
    BackHandler(enabled = true) {}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    )
}
