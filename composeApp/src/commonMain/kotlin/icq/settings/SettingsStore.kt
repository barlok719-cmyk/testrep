package icq.settings

interface SettingsStore {
    fun get(): UserSettings
    fun update(transform: (UserSettings) -> UserSettings): UserSettings
    fun set(settings: UserSettings): UserSettings
}
