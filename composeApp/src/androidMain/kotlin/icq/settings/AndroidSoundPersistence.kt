package icq.settings

import android.content.Context
import android.util.Log

class AndroidSoundPersistence(
    context: Context,
) : SoundPersistence {

    private val prefs = context.applicationContext
        .getSharedPreferences("zombiq_sound_settings", Context.MODE_PRIVATE)

    override fun load(): SoundSettings? {
        val raw = prefs.getString(KEY, null) ?: return null
        val decoded = SoundJsonCodec.decode(raw)
        if (decoded != null) {
            Log.i("ZombiQ", "sound settings loaded active=${decoded.activeChatSoundId} sent=${decoded.sentSoundId}")
        }
        return decoded
    }

    override fun save(settings: SoundSettings) {
        val text = SoundJsonCodec.encode(settings)
        val ok = prefs.edit().putString(KEY, text).commit()
        Log.i("ZombiQ", "sound settings save ok=$ok active=${settings.activeChatSoundId}")
    }

    companion object {
        private const val KEY = "json"
    }
}
