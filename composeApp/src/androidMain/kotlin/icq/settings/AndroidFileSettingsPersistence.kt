package icq.settings

import android.content.Context
import java.io.File

class AndroidFileSettingsPersistence(
    context: Context,
    fileName: String = "user_settings.json",
) : SettingsPersistence {

    private val file = File(context.applicationContext.filesDir, fileName)

    override fun load(): UserSettings? {
        if (!file.exists()) return null
        val text = file.readText(Charsets.UTF_8)
        if (text.isBlank()) return null
        return SettingsJsonCodec.decode(text)
    }

    override fun save(settings: UserSettings) {
        val text = SettingsJsonCodec.encode(settings)
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text, Charsets.UTF_8)
        if (!tmp.renameTo(file)) {
            file.writeText(text, Charsets.UTF_8)
            tmp.delete()
        }
    }
}
