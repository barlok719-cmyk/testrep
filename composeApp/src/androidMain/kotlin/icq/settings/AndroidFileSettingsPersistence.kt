package icq.settings

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Dual storage: SharedPreferences (commit) + file.
 * Prefs survive process death more reliably than only a file write.
 */
class AndroidFileSettingsPersistence(
    context: Context,
    fileName: String = "user_settings.json",
) : SettingsPersistence {

    private val app = context.applicationContext
    private val file = File(app.filesDir, fileName)
    private val prefs = app.getSharedPreferences("zombiq_user_settings", Context.MODE_PRIVATE)

    override fun load(): UserSettings? {
        val fromPrefs = prefs.getString(KEY, null)
        if (!fromPrefs.isNullOrBlank()) {
            val decoded = SettingsJsonCodec.decode(fromPrefs)
            if (decoded != null) {
                Log.i("ZombiQ", "settings load prefs status=${decoded.status.name}")
                return decoded
            }
        }
        if (!file.exists()) return null
        val text = file.readText(Charsets.UTF_8)
        if (text.isBlank()) return null
        val decoded = SettingsJsonCodec.decode(text)
        if (decoded != null) {
            // migrate into prefs
            prefs.edit().putString(KEY, text).commit()
            Log.i("ZombiQ", "settings load file→prefs status=${decoded.status.name}")
        }
        return decoded
    }

    override fun save(settings: UserSettings) {
        val text = SettingsJsonCodec.encode(settings)
        val ok = prefs.edit().putString(KEY, text).commit()
        Log.i("ZombiQ", "settings save prefs ok=$ok status=${settings.status.name} textLen=${settings.statusText.length}")
        try {
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(text, Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(text, Charsets.UTF_8)
                tmp.delete()
            }
        } catch (e: Exception) {
            Log.e("ZombiQ", "settings file save failed", e)
        }
    }

    companion object {
        private const val KEY = "json"
    }
}
