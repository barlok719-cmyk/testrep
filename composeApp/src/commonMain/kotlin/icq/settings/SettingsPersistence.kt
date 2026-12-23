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

object SettingsJsonCodec {
    fun encode(s: UserSettings): String {
        val name = escape(s.displayName)
        val text = escape(s.statusText)
        // Enum name is stable across atlas renames
        val st = s.status.name
        val skin = escape(s.skinId)
        val loc = s.locale.code
        return """{"name":"$name","status":"$st","text":"$text","skin":"$skin","locale":"$loc"}"""
    }

    fun decode(raw: String): UserSettings? {
        val t = raw.trim()
        if (t.isEmpty()) return null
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

    private fun stringField(obj: String, key: String): String? {
        val re = Regex("\"$key\"\\s*:\\s*\"((?:\\.|[^\"\\])*)\"")
        val m = re.find(obj) ?: return null
        return unescape(m.groupValues[1])
    }

    private fun escape(s: String): String = buildString {
        for (c in s) {
            when (c) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                else -> append(c)
            }
        }
    }

    private fun unescape(s: String): String = buildString {
        var i = 0
        while (i < s.length) {
            if (s[i] == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> append('\n')
                    '"' -> append('"')
                    '\\' -> append('\\')
                    else -> append(s[i + 1])
                }
                i += 2
            } else {
                append(s[i])
                i++
            }
        }
    }
}
