package icq.settings

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Temporary tones until original ICQ WAV/MID are extracted from the JAR.
 */
class AndroidSoundPlayer(
    context: Context,
) : SoundPlayer {

    private val app = context.applicationContext
    private val tone by lazy {
        try {
            ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        } catch (_: Throwable) {
            null
        }
    }

    private fun cfg() = SoundLocator.settings

    override fun playIncoming() {
        val s = cfg()
        if (!s.masterEnabled || !s.incomingEnabled || s.incomingSoundId == "off") return
        try {
            val t = when (s.incomingSoundId) {
                "soft" -> ToneGenerator.TONE_PROP_ACK
                "icq" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
                else -> ToneGenerator.TONE_PROP_BEEP
            }
            tone?.startTone(t, 180)
        } catch (_: Throwable) {
        }
        if (s.vibrationEnabled) vibrateShort()
    }

    override fun playTyping() {
        val s = cfg()
        if (!s.masterEnabled || !s.typingEnabled || s.typingSoundId == "off") return
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_PROMPT, 40)
        } catch (_: Throwable) {
        }
    }

    override fun playSent() {
        val s = cfg()
        if (!s.masterEnabled || !s.sentEnabled) return
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_ACK, 60)
        } catch (_: Throwable) {
        }
    }

    override fun vibrateShort() {
        if (!cfg().vibrationEnabled) return
        try {
            val v = if (Build.VERSION.SDK_INT >= 31) {
                val vm = app.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (v == null || !v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(40)
            }
        } catch (_: Throwable) {
        }
    }
}
