package icq.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.log.LogLocator
import icq.log.error
import icq.log.info

class PersistentSettingsStore(
    private val persistence: SettingsPersistence,
    initial: UserSettings = UserSettings.Default,
) : SettingsStore {

    private val log get() = LogLocator.logger

    var current by mutableStateOf(loadOrDefault(initial))
        private set

    override fun get(): UserSettings = current

    override fun set(settings: UserSettings): UserSettings {
        current = settings
        try {
            persistence.save(settings)
            log.info(
                where = "PersistentSettingsStore.set",
                message = "Настройки сохранены",
                code = "SET_SAVE_OK",
                detail = "status=${settings.status.resourceName}",
            )
        } catch (e: Exception) {
            log.error(
                where = "PersistentSettingsStore.set",
                message = "Не удалось сохранить настройки",
                code = "SET_SAVE_FAIL",
                detail = e.message,
            )
        }
        return current
    }

    override fun update(transform: (UserSettings) -> UserSettings): UserSettings =
        set(transform(current))

    private fun loadOrDefault(fallback: UserSettings): UserSettings {
        return try {
            val loaded = persistence.load()
            if (loaded != null) {
                log.info(
                    where = "PersistentSettingsStore.load",
                    message = "Настройки загружены с диска",
                    code = "SET_LOAD_OK",
                    detail = "status=${loaded.status.resourceName}",
                )
                loaded
            } else {
                log.info(
                    where = "PersistentSettingsStore.load",
                    message = "Настроек на диске нет — дефолт",
                    code = "SET_LOAD_EMPTY",
                )
                fallback
            }
        } catch (e: Exception) {
            log.error(
                where = "PersistentSettingsStore.load",
                message = "Ошибка чтения настроек",
                code = "SET_LOAD_FAIL",
                detail = e.message,
            )
            fallback
        }
    }
}
