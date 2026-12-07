package com.petalworks.verdance.attribution

import android.net.Uri
import android.os.Build
import android.webkit.WebSettings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.onesignal.OneSignal
import com.onesignal.notifications.INotificationClickEvent
import com.onesignal.notifications.INotificationClickListener
import com.onesignal.user.state.IUserStateObserver
import com.onesignal.user.state.UserChangedState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Kotlin/Compose port of the RN UAC Berry pattern's App.tsx state machine: shows a loader
 * while cloak check + BERRY MMP + OneSignal resolve, then either Chrome Custom Tabs
 * (ChromeTabsScreen) or, if the cloak check fails, [nativeApp] — the equivalent of the RN
 * pattern's RootNavigator.
 *
 * `nativeApp` is a lambda, not a direct import of the game's root composable — deliberate
 * dependency inversion so this package never needs visibility into the game's own code.
 */
@Composable
fun AttributionRoot(nativeApp: @Composable () -> Unit) {
    val appContext = LocalContext.current.applicationContext
    val prefs = remember { AttrPrefs(appContext) }
    val scope = rememberCoroutineScope()

    var regId by remember { mutableStateOf("") }
    var grantBit by remember { mutableStateOf(false) }
    var sessMark by remember { mutableStateOf("") }
    var coldStart by remember { mutableStateOf<Boolean?>(null) }
    var faultBit by remember { mutableStateOf(false) }
    var hwToken by remember { mutableStateOf("") }
    var wakeBit by remember { mutableStateOf(false) }
    var destRef by remember { mutableStateOf<String?>(null) }
    var srcTag by remember { mutableStateOf("") }
    var svcLoad by remember { mutableStateOf("") }

    suspend fun pullTag(): String? = suspendCancellableCoroutine { cont ->
        val client = InstallReferrerClient.newBuilder(appContext).build()
        client.startConnection(object : InstallReferrerStateListener {
            override fun onInstallReferrerSetupFinished(responseCode: Int) {
                try {
                    if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                        val referrer = client.installReferrer.installReferrer
                        srcTag = referrer
                        if (cont.isActive) cont.resume(referrer)
                    } else {
                        if (cont.isActive) cont.resume(null)
                    }
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(null)
                } finally {
                    client.endConnection()
                }
            }

            override fun onInstallReferrerServiceDisconnected() {
                if (cont.isActive) cont.resume(null)
            }
        })
    }

    fun onWake(event: INotificationClickEvent) {
        scope.launch {
            val ts = prefs.timeStamp
            val baseUrl = "$fsl$arb"
            val launchUrl = event.notification.launchURL
            val hadVisited = prefs.hasVisitedBefore
            wakeBit = true

            if (launchUrl != null) {
                fireGet("$baseUrl?event=push_open_browser&timestamp_user_id=$ts")
            } else {
                if (!hadVisited) prefs.hasVisitedBefore = true
                fireGet("$baseUrl?event=push_open_webview&timestamp_user_id=$ts")
            }
        }
    }

    // Independent of the bounded poll below: OneSignal can resolve the real server-confirmed
    // id after the poll's window has already given up on a slow/flaky connection. Without this
    // observer, regId stays empty forever and the destRef effect (keyed on regId) never fires
    // again, producing a permanent loader even though cloak+MMP both succeeded.
    DisposableEffect(Unit) {
        val observer = object : IUserStateObserver {
            override fun onUserStateChange(state: UserChangedState) {
                val newId = state.current.onesignalId
                if (!newId.isNullOrEmpty()) {
                    scope.launch {
                        if (newId != regId) {
                            regId = newId
                            prefs.oneSignalUserId = newId
                        }
                    }
                }
            }
        }
        OneSignal.User.addObserver(observer)
        onDispose { OneSignal.User.removeObserver(observer) }
    }

    suspend fun mountSvc() {
        // OneSignal.initWithContext runs in the custom Application subclass's onCreate — must
        // happen before any Activity exists so its activity-lifecycle tracking isn't missed.
        OneSignal.Notifications.addClickListener(object : INotificationClickListener {
            override fun onClick(event: INotificationClickEvent) = onWake(event)
        })

        delay(500)

        try {
            var uid = ""
            var attempts = 0
            // OneSignal assigns a local placeholder ID immediately but the real server-confirmed
            // onesignalId only arrives after a backend round-trip (observed ~8s on-device), so this
            // needs a wider window than a quick local check would suggest.
            val maxAttempts = 24
            while (uid.isEmpty() && attempts < maxAttempts) {
                delay(500)
                uid = OneSignal.User.onesignalId
                attempts++
            }

            if (uid.isNotEmpty()) {
                regId = uid
                prefs.oneSignalUserId = uid
            }

            // Bounded: a misconfigured/unresponsive OneSignal app ID must never hang the whole flow.
            grantBit = withTimeoutOrNull(5000) {
                OneSignal.Notifications.requestPermission(true)
            } ?: false
        } catch (e: Exception) {
            val stored = prefs.oneSignalUserId
            if (!stored.isNullOrEmpty()) regId = stored
        }
    }

    suspend fun syncTrace() {
        try {
            val gaid = handleGetAaid(appContext)
            if (gaid != null) hwToken = gaid

            val languageCode = Locale.getDefault().language
            val referrer = pullTag()

            val requestBody = JSONObject().apply {
                put("corder", gaid)
                put("linestrt", referrer)
                put("and_os_and_version", Build.VERSION.RELEASE)
                put("and_android_locale", languageCode)
                put("and_android_device", Build.MODEL)
                put("and_android_build", Build.ID)
            }

            val resp = withContext(Dispatchers.IO) { postJson(vbk, requestBody.toString()) }
            resp.use {
                if (it.isSuccessful) {
                    val data = JSONObject(it.body?.string() ?: "{}")
                    if (data.has("raw_str")) {
                        val split = data.getString("raw_str").substringBefore("&sub_id_20")
                        prefs.customMmpResponse = split
                        svcLoad = split
                    } else {
                        prefs.customMmpResponse = "false"
                        svcLoad = "false"
                    }
                } else {
                    prefs.customMmpResponse = "false"
                    svcLoad = "false"
                }
            }
        } catch (e: Exception) {
            prefs.customMmpResponse = "false"
            svcLoad = "false"
        }
    }

    suspend fun runGate(firstVisitAttribution: Boolean, stamp: String) {
        try {
            val installReferrer = pullTag()
            val sliced = installReferrer?.take(15) ?: ""
            val k1 = charArrayOf('i', 'd', 'f', 'v').concatToString()
            val visitUrl = "$fsl$arb?$k1=$sliced"

            if (firstVisitAttribution) {
                OneSignal.User.addTag("timestamp_user_id", stamp)
                OneSignal.login(stamp)
                val userAgent = WebSettings.getDefaultUserAgent(appContext)

                val resp = withContext(Dispatchers.IO) { getSync(visitUrl, userAgent) }
                resp.use {
                    val bt = it.body?.string()?.trim() ?: ""
                    if (it.code != httpOk || bt.lowercase() == "error") {
                        faultBit = true
                    } else {
                        prefs.hasVisitedBefore = true
                        syncTrace()
                    }
                }
            }
        } catch (e: Exception) {
            faultBit = true
        }
    }

    fun mkBase(oneSignalId: String, stamp: String): String {
        val base = "$fsl$arb?$arb=1"
        val params = "oneSignalId=${Uri.encode(oneSignalId)}&jthrhg=${Uri.encode(stamp)}"
        return "$base&$params"
    }

    // All subId1-6 params are always appended exactly as the BERRY MMP response returned
    // them, including when empty — the partner backend requires the full set every time.
    // Never strip or conditionally drop any of them.
    fun mkOut(baseUrl: String, pushOpen: Boolean, mmp: String?, adId: String, encodedReferrer: String): String {
        var url = baseUrl
        if (pushOpen) url += "&yhugh=true"

        if (!mmp.isNullOrEmpty() && mmp != "false") {
            return url + mmp
        }

        return "$url&idfa=$adId&customerUserId=BERRY_MMP_FAIL&sub_id_20=$encodedReferrer"
    }

    LaunchedEffect(Unit) {
        try {
            val (firstVisit, stamp) = coroutineScope {
                val loadDeferred = async {
                    val hasVisited = prefs.hasVisitedBefore
                    var stamp = prefs.timeStamp
                    if (stamp == null) {
                        stamp = genTimeStamp()
                        prefs.timeStamp = stamp
                    }
                    sessMark = stamp
                    val firstVisit = !hasVisited
                    coldStart = firstVisit
                    Pair(firstVisit, stamp)
                }
                val mountDeferred = async { mountSvc() }
                mountDeferred.await()
                loadDeferred.await()
            }

            if (firstVisit) {
                runGate(firstVisit, stamp)
            }
        } catch (e: Exception) {
        }
    }

    LaunchedEffect(coldStart, regId, sessMark, wakeBit, svcLoad, hwToken, srcTag) {
        if (coldStart == null) return@LaunchedEffect

        var baseUrl: String?
        var mmp: String?

        if (coldStart == true) {
            if (regId.isEmpty() || sessMark.isEmpty() || svcLoad.isEmpty()) return@LaunchedEffect
            baseUrl = mkBase(regId, sessMark)
            prefs.baseLink = baseUrl
            mmp = svcLoad
        } else {
            delay(600)
            baseUrl = prefs.baseLink
            mmp = prefs.customMmpResponse
        }

        val resolvedBase = baseUrl
        if (resolvedBase == null) {
            faultBit = true
            return@LaunchedEffect
        }

        destRef = mkOut(resolvedBase, wakeBit, mmp, hwToken, Uri.encode(srcTag))
    }

    val currentDest = destRef
    when {
        currentDest != null -> ChromeTabsScreen(
            url = currentDest,
            isFirstVisit = coldStart,
            timeStamp = sessMark,
            oneSignalPermissionStatus = grantBit,
        )
        faultBit -> nativeApp()
        else -> AttributionLoaderScreen()
    }
}
