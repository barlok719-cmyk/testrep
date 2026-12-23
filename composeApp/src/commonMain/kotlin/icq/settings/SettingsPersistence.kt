package icq.settings

import icq.i18n.AppLocale
import icq.theme.IcStatus

interface SettingsPersistence {
    fun load(): UserSettings?
    fun save(settings: UserSettings)
}

class NoOpSettingsPersistence : SettingsPersistence {
    override fun load(): UserSettings? = null
    override fun save(settings: UserSettings) = Unit
}

/**
 * Tiny JSON codec without Regex (broken character-class escaping caused SET_LOAD_FAIL).
 * Format: {"name":"...","status":"Away","text":"...","skin":"...","locale":"ru"}
 */
object SettingsJsonCodec {
    fun encode(s: UserSettings): String {
        val name = escape(s.displayName)
        val text = escape(s.statusText)
        val st = s.status.name
        val skin = escape(s.skinId)
        val loc = s.locale.code
        return "{" +
            "\"name\":\"$name\"" +
            ",\"status\":\"$st\"" +
            ",\"text\":\"$text\"" +
            ",\"skin\":\"$skin\"" +
            ",\"locale\":\"$loc\"" +
            "}"
    }

    fun decode(raw: String): UserSettings? {
        val t = raw.trim()
        if (t.isEmpty() || !t.startsWith("{")) return null
        val name = stringField(t, "name") ?: return null
        val statusRaw = stringField(t, "status") ?: IcStatus.Available.name
        val text = stringField(t, "text") ?: ""
        val skin = stringField(t, "skin") ?: "classic_dark"
        val locale = AppLocale.fromCode(stringField(t, "locale"))
        val status = IcStatus.entries.find { it.name.equals(statusRaw, ignoreCase = true) }
            ?: IcStatus.fromResourceName(statusRaw)
            ?: IcStatus.Available
        return UserSettings(
            displayName = name,
            status = status,
            statusText = text,
            skinId = skin,
            locale = locale,
        )
    }

    /** Find "key":"value" without Regex. */
    private fun stringField(obj: String, key: String): String? {
        val needle = "\"$key\""
        var i = obj.indexOf(needle)
        if (i < 0) return null
        i += needle.length
        // skip whitespace and colon
        while (i < obj.length && obj[i].isWhitespace()) i++
        if (i >= obj.length || obj[i] != ':') return null
        i++
        while (i < obj.length && obj[i].isWhitespace()) i++
        if (i >= obj.length || obj[i] != '"') return null
        i++ // past opening quote
        val sb = StringBuilder()
        while (i < obj.length) {
            val c = obj[i]
            if (c == '\\' && i + 1 < obj.length) {
                when (val n = obj[i + 1]) {
                    'n' -> sb.append('\n')
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    't' -> sb.append('\t')
                    else -> sb.append(n)
                }
                i += 2
            } else if (c == '"') {
                return sb.toString()
            } else {
                sb.append(c)
                i++
            }
        }
        return null
    }

    private fun escape(s: String): String = buildString {
        for (c in s) {
            when (c) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
    }
}
