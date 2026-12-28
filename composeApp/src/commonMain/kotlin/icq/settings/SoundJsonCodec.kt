package icq.settings

/**
 * Minimal JSON encode/decode for [SoundSettings] (no external JSON lib).
 * Keys match field names; unknown keys ignored.
 */
object SoundJsonCodec {

    fun encode(s: SoundSettings): String {
        fun b(v: Boolean) = if (v) "true" else "false"
        fun q(v: String) = "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        return buildString {
            append('{')
            append("\"masterEnabled\":").append(b(s.masterEnabled)).append(',')
            append("\"incomingEnabled\":").append(b(s.incomingEnabled)).append(',')
            append("\"typingEnabled\":").append(b(s.typingEnabled)).append(',')
            append("\"sentEnabled\":").append(b(s.sentEnabled)).append(',')
            append("\"vibrationEnabled\":").append(b(s.vibrationEnabled)).append(',')
            append("\"incomingSoundId\":").append(q(s.incomingSoundId)).append(',')
            append("\"activeChatSoundId\":").append(q(s.activeChatSoundId)).append(',')
            append("\"typingSoundId\":").append(q(s.typingSoundId)).append(',')
            append("\"sentSoundId\":").append(q(s.sentSoundId)).append(',')
            append("\"onlineEnabled\":").append(b(s.onlineEnabled)).append(',')
            append("\"onlineSoundId\":").append(q(s.onlineSoundId)).append(',')
            append("\"offlineEnabled\":").append(b(s.offlineEnabled)).append(',')
            append("\"offlineSoundId\":").append(q(s.offlineSoundId)).append(',')
            append("\"volume\":").append(s.volume).append(',')
            append("\"vibePattern\":").append(q(s.vibePattern))
            append('}')
        }
    }

    fun decode(text: String): SoundSettings? {
        if (text.isBlank()) return null
        return try {
            fun str(key: String, default: String): String {
                val needle = "\"$key\""
                val i = text.indexOf(needle)
                if (i < 0) return default
                val colon = text.indexOf(':', i + needle.length)
                if (colon < 0) return default
                val q1 = text.indexOf('"', colon + 1)
                if (q1 < 0) return default
                val q2 = text.indexOf('"', q1 + 1)
                if (q2 < 0) return default
                return text.substring(q1 + 1, q2)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
            }
            fun bool(key: String, default: Boolean): Boolean {
                val needle = "\"$key\""
                val i = text.indexOf(needle)
                if (i < 0) return default
                val colon = text.indexOf(':', i + needle.length)
                if (colon < 0) return default
                val rest = text.substring(colon + 1).trimStart()
                return when {
                    rest.startsWith("true") -> true
                    rest.startsWith("false") -> false
                    else -> default
                }
            }
            fun int(key: String, default: Int): Int {
                val needle = "\"$key\""
                val i = text.indexOf(needle)
                if (i < 0) return default
                val colon = text.indexOf(':', i + needle.length)
                if (colon < 0) return default
                val rest = text.substring(colon + 1).trimStart()
                val num = rest.takeWhile { it.isDigit() || it == '-' }
                return num.toIntOrNull() ?: default
            }
            val d = SoundSettings.Default
            SoundSettings(
                masterEnabled = bool("masterEnabled", d.masterEnabled),
                incomingEnabled = bool("incomingEnabled", d.incomingEnabled),
                typingEnabled = bool("typingEnabled", d.typingEnabled),
                sentEnabled = bool("sentEnabled", d.sentEnabled),
                vibrationEnabled = bool("vibrationEnabled", d.vibrationEnabled),
                incomingSoundId = str("incomingSoundId", d.incomingSoundId),
                activeChatSoundId = str("activeChatSoundId", d.activeChatSoundId),
                typingSoundId = str("typingSoundId", d.typingSoundId),
                sentSoundId = str("sentSoundId", d.sentSoundId),
                onlineEnabled = bool("onlineEnabled", d.onlineEnabled),
                onlineSoundId = str("onlineSoundId", d.onlineSoundId),
                offlineEnabled = bool("offlineEnabled", d.offlineEnabled),
                offlineSoundId = str("offlineSoundId", d.offlineSoundId),
                volume = int("volume", d.volume).coerceIn(0, 100),
                vibePattern = str("vibePattern", d.vibePattern),
            )
        } catch (_: Throwable) {
            null
        }
    }
}
