package icq.settings

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Plays extracted ICQ MP3s from res/raw when available; ToneGenerator fallback.
 * Vibration preview does not require the master toggle (tap-to-try in settings).
 */
class AndroidSoundPlayer(
    context: Context,
) : SoundPlayer {

    private val app = context.applicationContext
    private var volumePercent: Int = 80
    private var tone: ToneGenerator? = null

    private fun cfg() = SoundLocator.settings

    private fun vol(): Float = (volumePercent.coerceIn(0, 100) / 100f)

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

    /** Play raw resource by name (without extension). Returns false if missing. */
    private fun playRaw(resName: String): Boolean {
        val id = app.resources.getIdentifier(resName, "raw", app.packageName)
        if (id == 0) return false
        return try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            val afd = app.resources.openRawResourceFd(id)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            val v = vol()
            mp.setVolume(v, v)
            mp.setOnCompletionListener { p ->
                try {
                    p.release()
                } catch (_: Throwable) {
                }
            }
            mp.setOnErrorListener { p, _, _ ->
                try {
                    p.release()
                } catch (_: Throwable) {
                }
                true
            }
            mp.prepare()
            mp.start()
            true
        } catch (_: Throwable) {
            false
        }
    }

    override fun playIncoming() {
        val s = cfg()
        if (!s.masterEnabled || !s.incomingEnabled || s.incomingSoundId == "off") return
        val played = when (s.incomingSoundId) {
            "icq", "msg" -> playRaw("icq_incoming") || playRaw("icq_contact")
            "soft" -> playRaw("icq_outgoing")
            "high" -> playRaw("icq_signin") || playRaw("icq_incoming")
            else -> playRaw("icq_incoming")
        }
        if (!played) {
            try {
                val t = when (s.incomingSoundId) {
                    "soft" -> ToneGenerator.TONE_PROP_ACK
                    "icq" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
                    "high" -> ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE
                    else -> ToneGenerator.TONE_PROP_BEEP
                }
                ensureTone()?.startTone(t, 180)
            } catch (_: Throwable) {
            }
        }
        if (s.vibrationEnabled && s.vibePattern != "off") vibratePattern(s.vibePattern)
    }

    override fun playTyping() {
        val s = cfg()
        if (!s.masterEnabled || !s.typingEnabled || s.typingSoundId == "off") return
        // Typing stays short system tick (ICQ had tiny click; full MP3 is too long)
        try {
            ensureTone()?.startTone(ToneGenerator.TONE_PROP_PROMPT, 35)
        } catch (_: Throwable) {
        }
    }

    override fun playSent() {
        val s = cfg()
        if (!s.masterEnabled || !s.sentEnabled) return
        if (!playRaw("icq_outgoing")) {
            try {
                ensureTone()?.startTone(ToneGenerator.TONE_PROP_ACK, 50)
            } catch (_: Throwable) {
            }
        }
    }

    override fun vibratePreview() {
        // Tap-to-try: always fire for selected pattern, even before toggles settle
        val pattern = cfg().vibePattern
        if (pattern == "off") return
        vibratePattern(pattern)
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
                    "double" -> VibrationEffect.createWaveform(longArrayOf(0, 45, 70, 45), -1)
                    "long" -> VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE)
                    else -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                v.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (pattern) {
                    "double" -> v.vibrate(longArrayOf(0, 45, 70, 45), -1)
                    "long" -> v.vibrate(180)
                    else -> v.vibrate(50)
                }
            }
        } catch (_: Throwable) {
        }
    }
}
