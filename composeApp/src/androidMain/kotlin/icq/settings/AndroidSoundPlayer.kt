package icq.settings

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * System tones until original ICQ samples are extracted from the JAR.
 * play* methods respect SoundLocator.settings (volume, toggles, vibe).
 */
class AndroidSoundPlayer(
    context: Context,
) : SoundPlayer {

    private val app = context.applicationContext
    private var volumePercent: Int = 80
    private var tone: ToneGenerator? = null

    private fun cfg() = SoundLocator.settings

    private fun ensureTone(): ToneGenerator? {
        if (tone == null) {
            try {
                tone = ToneGenerator(AudioManager.STREAM_MUSIC, volumePercent.coerceIn(0, 100))
            } catch (_: Throwable) {
                tone = null
            }
        }
        return tone
    }

    override fun applyVolume(volume0to100: Int) {
        volumePercent = volume0to100.coerceIn(0, 100)
        try {
            tone?.release()
        } catch (_: Throwable) {
        }
        tone = null
        ensureTone()
    }

    override fun playIncoming() {
        val s = cfg()
        if (!s.masterEnabled || !s.incomingEnabled || s.incomingSoundId == "off") return
        try {
            val t = when (s.incomingSoundId) {
                "soft" -> ToneGenerator.TONE_PROP_ACK
                "icq" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
                "high" -> ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE
                else -> ToneGenerator.TONE_PROP_BEEP
            }
            val dur = when (s.incomingSoundId) {
                "high" -> 280
                "soft" -> 120
                else -> 180
            }
            ensureTone()?.startTone(t, dur)
        } catch (_: Throwable) {
        }
        if (s.vibrationEnabled && s.vibePattern != "off") vibratePattern(s.vibePattern)
    }

    override fun playTyping() {
        val s = cfg()
        if (!s.masterEnabled || !s.typingEnabled || s.typingSoundId == "off") return
        try {
            ensureTone()?.startTone(ToneGenerator.TONE_PROP_PROMPT, 35)
        } catch (_: Throwable) {
        }
    }

    override fun playSent() {
        val s = cfg()
        if (!s.masterEnabled || !s.sentEnabled) return
        try {
            ensureTone()?.startTone(ToneGenerator.TONE_PROP_ACK, 50)
        } catch (_: Throwable) {
        }
    }

    override fun vibratePreview() {
        val s = cfg()
        if (!s.vibrationEnabled || s.vibePattern == "off") return
        vibratePattern(s.vibePattern)
    }

    private fun vibratePattern(pattern: String) {
        try {
            val v = if (Build.VERSION.SDK_INT >= 31) {
                app.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= 26) {
                val effect = when (pattern) {
                    "double" -> VibrationEffect.createWaveform(longArrayOf(0, 40, 60, 40), -1)
                    "long" -> VibrationEffect.createOneShot(160, VibrationEffect.DEFAULT_AMPLITUDE)
                    else -> VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                v.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (pattern) {
                    "double" -> v.vibrate(longArrayOf(0, 40, 60, 40), -1)
                    "long" -> v.vibrate(160)
                    else -> v.vibrate(40)
                }
            }
        } catch (_: Throwable) {
        }
    }
}
