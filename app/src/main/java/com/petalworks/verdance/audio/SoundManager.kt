package com.petalworks.verdance.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Short one-shot effects, mapped to stock DTMF/supervisory tones — no audio assets to ship. */
enum class Sfx { PLANT, BLOOM, CAPTURE, OVERRUN, GAMEOVER }

/**
 * Owns SFX and haptics. No music, no bundled audio files — [ToneGenerator] beeps keep the game
 * light. Every call is wrapped: some OEM builds throw when the tone hardware is busy.
 */
class SoundManager(context: Context) {

    var sfxEnabled = true
    var vibrationEnabled = true

    private val tones: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 70)
    }.getOrNull()

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun applySettings(sfx: Boolean, vibration: Boolean) {
        sfxEnabled = sfx
        vibrationEnabled = vibration
    }

    fun play(sfx: Sfx) {
        if (!sfxEnabled) return
        val tone = when (sfx) {
            Sfx.PLANT -> ToneGenerator.TONE_PROP_BEEP
            Sfx.BLOOM -> ToneGenerator.TONE_PROP_BEEP2
            Sfx.CAPTURE -> ToneGenerator.TONE_PROP_ACK
            Sfx.OVERRUN -> ToneGenerator.TONE_CDMA_NETWORK_BUSY
            Sfx.GAMEOVER -> ToneGenerator.TONE_CDMA_ABBR_ALERT
        }
        runCatching { tones?.startTone(tone, 90) }
    }

    fun vibrate(millis: Long, amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
        if (!vibrationEnabled) return
        runCatching {
            vibrator?.vibrate(VibrationEffect.createOneShot(millis, amplitude))
        }
    }

    fun release() {
        runCatching { tones?.release() }
    }
}
