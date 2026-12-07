package com.petalworks.verdance.attribution

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

internal val httpClient = OkHttpClient()

private val h1 = charArrayOf('C', 'o', 'n', 't', 'e', 'n', 't', '-', 'T', 'y', 'p', 'e').concatToString()
private val h1v = charArrayOf(
    'a', 'p', 'p', 'l', 'i', 'c', 'a', 't', 'i', 'o', 'n', '/', 'j', 's', 'o', 'n',
).concatToString()
private val h2 = charArrayOf('U', 's', 'e', 'r', '-', 'A', 'g', 'e', 'n', 't').concatToString()

internal const val httpOk = 0xC8 // 200

internal fun postJson(url: String, body: String, userAgent: String? = null): okhttp3.Response {
    val builder = Request.Builder()
        .url(url)
        .post(body.toRequestBody(h1v.toMediaType()))
        .addHeader(h1, h1v)
    if (userAgent != null) builder.addHeader(h2, userAgent)
    return httpClient.newCall(builder.build()).execute()
}

internal fun getSync(url: String, userAgent: String? = null): okhttp3.Response {
    val builder = Request.Builder().url(url)
    if (userAgent != null) builder.addHeader(h2, userAgent)
    return httpClient.newCall(builder.build()).execute()
}

internal fun fireGet(url: String) {
    val request = Request.Builder().url(url).build()
    httpClient.newCall(request).enqueue(object : okhttp3.Callback {
        override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
            response.close()
        }
    })
}
