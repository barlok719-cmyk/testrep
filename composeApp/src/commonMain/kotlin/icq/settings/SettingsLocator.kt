package icq.settings

object SettingsLocator {
    @Volatile
    private var store: SettingsStore = InMemorySettingsStore()

    val settings: SettingsStore
        get() = store

    fun current(): UserSettings = store.get()

    fun install(settingsStore: SettingsStore) {
        store = settingsStore
    }
}
