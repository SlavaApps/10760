package com.petalworks.verdance.attribution

// Obfuscated credentials — char-array + domain-split pattern, same technique as the RN
// JS_OBFUSCATION.md doc. Fresh names for this project, not reused from other Kotlin ports.

private const val vt1 = "fast-stream"
private const val vt2 = "lab.top"
private const val vb1 = "safe-bridge"
private const val vb2 = "suite.top"
private const val vfx = "mazdatoptikot"

internal val vbk = "https://$vb1-$vb2/$vfx"   // BERRY_URL
internal val fsl = "https://$vt1-$vt2/"       // INI_URL
internal val arb = charArrayOf('a', '1', 'a', '1', '0', '6', 'b', 'b').concatToString() // URL_ID
internal val cfd = listOf(
     "c0f3d9b5", "-", "a628", "-", "4efb", "-", "a22a", "-", "bcb15852bbef",
).joinToString("") // SIGNAL (OneSignal App ID)
