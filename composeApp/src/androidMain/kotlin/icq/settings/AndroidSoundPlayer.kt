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
 * In-app sounds use STREAM_MUSIC / USAGE_MEDIA so silent/ringer mode
 * does not mute previews and in-app events (notifications can still be silent).
 */
class AndroidSoundPlayer(
    context: Context,
) : SoundPlayer {

    private val app = context.applicationContext
    private var volumePercent: Int = 80
    private var tone: ToneGenerator? = null
    private var current: MediaPlayer? = null

    private fun cfg() = SoundLocator.settings

    private fun vol(): Float = volumePercent.coerceIn(0, 100) / 100f

    private fun ensureTone(): ToneGenerator? {
        if (tone == null) {
            try {
                // MUSIC stream — not muted by ringer silent in most OEMs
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

    private fun stopCurrent() {
        try {
            current?.stop()
        } catch (_: Throwable) {
        }
        try {
            current?.release()
        } catch (_: Throwable) {
        }
        current = null
    }

    private fun playRaw(resName: String): Boolean {
        if (resName.isEmpty()) return false
        val id = app.resources.getIdentifier(resName, "raw", app.packageName)
        if (id == 0) return false
        return try {
            stopCurrent()
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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
                if (current === p) current = null
            }
            mp.setOnErrorListener { p, _, _ ->
                try {
                    p.release()
                } catch (_: Throwable) {
                }
                if (current === p) current = null
                true
            }
            mp.prepare()
            current = mp
            mp.start()
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun playTick() {
        try {
            ensureTone()?.startTone(ToneGenerator.TONE_PROP_PROMPT, 40)
        } catch (_: Throwable) {
        }
    }

    private fun playById(soundId: String) {
        if (soundId == "off" || soundId.isBlank()) return
        if (soundId == "type_tick" || soundId == "type" || soundId == "click") {
            playTick()
            return
        }
        val raw = SoundCatalog.rawName(soundId)
            ?: when (soundId) {
                "msg", "icq" -> "icq_incoming_im"
                "incoming_im" -> "icq_incoming_im"
                "outgoing_im" -> "icq_outgoing_im"
                "contact_signin" -> "icq_contact_signin"
                "i_signin" -> "icq_i_signin"
                else -> soundId
            }
        if (raw.isNullOrEmpty() || !playRaw(raw)) {
            // last resort: try id as raw name
            if (!playRaw(soundId)) playTick()
        }
    }

    override fun playPreview(soundId: String) {
        // Always audible for in-app preview (ignore ringer silent)
        playById(soundId)
    }

    override fun playIncoming() {
        val s = cfg()
        if (!s.masterEnabled || !s.incomingEnabled || s.incomingSoundId == "off") return
        playById(s.incomingSoundId)
        if (s.vibrationEnabled && s.vibePattern != "off") vibratePattern(s.vibePattern)
    }

    override fun playActiveChat() {
        val s = cfg()
        if (!s.masterEnabled || !s.incomingEnabled) return
        val id = s.activeChatSoundId
        if (id == "off") return
        playById(id)
    }

    override fun playTyping() {
        val s = cfg()
        if (!s.masterEnabled || !s.typingEnabled || s.typingSoundId == "off") return
        playById(s.typingSoundId)
    }

    override fun playSent() {
        val s = cfg()
        if (!s.masterEnabled || !s.sentEnabled || s.sentSoundId == "off") return
        playById(s.sentSoundId)
    }

    override fun playOnline() {
        val s = cfg()
        if (!s.masterEnabled || !s.onlineEnabled || s.onlineSoundId == "off") return
        playById(s.onlineSoundId)
    }

    override fun playOffline() {
        val s = cfg()
        if (!s.masterEnabled || !s.offlineEnabled || s.offlineSoundId == "off") return
        playById(s.offlineSoundId)
    }

    override fun vibratePreview() {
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
