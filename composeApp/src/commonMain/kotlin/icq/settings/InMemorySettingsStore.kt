package icq.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.log.LogLocator
import icq.log.info

class InMemorySettingsStore(
    initial: UserSettings = UserSettings.Default,
) : SettingsStore {

    private val log get() = LogLocator.logger

    var current by mutableStateOf(initial)
        private set

    override fun get(): UserSettings = current

    override fun set(settings: UserSettings): UserSettings {
        current = settings
        log.info(
            where = "SettingsStore.set",
            message = "Настройки обновлены",
            code = "SET_OK",
            detail = "status=${settings.status.resourceName} name=${settings.displayName}",
        )
        return current
    }

    override fun update(transform: (UserSettings) -> UserSettings): UserSettings =
        set(transform(current))
}
