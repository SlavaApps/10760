package com.petalworks.verdance.attribution

import android.content.Context

private val k0 = charArrayOf(
    'o', 'n', 'e', 'S', 'i', 'g', 'n', 'a', 'l', 'U', 's', 'e', 'r', 'I', 'd',
).concatToString()
private val kh = charArrayOf(
    'h', 'a', 's', 'V', 'i', 's', 'i', 't', 'e', 'd', 'B', 'e', 'f', 'o', 'r', 'e',
).concatToString()
private val kt = charArrayOf('t', 'i', 'm', 'e', 'S', 't', 'a', 'm', 'p').concatToString()
private val kb = charArrayOf('b', 'a', 's', 'e', 'L', 'i', 'n', 'k').concatToString()
private val km = charArrayOf(
    'c', 'u', 's', 't', 'o', 'm', 'M', 'm', 'p', 'R', 'e', 's', 'p', 'o', 'n', 's', 'e',
).concatToString()

/** SharedPreferences wrapper — the Kotlin equivalent of AsyncStorage in the RN pattern. */
internal class AttrPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("attr_state", Context.MODE_PRIVATE)

    var oneSignalUserId: String?
        get() = prefs.getString(k0, null)
        set(value) = prefs.edit().putString(k0, value).apply()

    var hasVisitedBefore: Boolean
        get() = prefs.getBoolean(kh, false)
        set(value) = prefs.edit().putBoolean(kh, value).apply()

    var timeStamp: String?
        get() = prefs.getString(kt, null)
        set(value) = prefs.edit().putString(kt, value).apply()

    var baseLink: String?
        get() = prefs.getString(kb, null)
        set(value) = prefs.edit().putString(kb, value).apply()

    var customMmpResponse: String?
        get() = prefs.getString(km, null)
        set(value) = prefs.edit().putString(km, value).apply()
}
