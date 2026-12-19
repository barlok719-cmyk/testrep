package icq.settings

import icq.theme.IcStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsStoreTest {

    @Test
    fun updateStatus() {
        val store = InMemorySettingsStore()
        store.update { it.copy(status = IcStatus.Away, statusText = "brb") }
        assertEquals(IcStatus.Away, store.get().status)
        assertEquals("brb", store.get().statusText)
    }

    @Test
    fun jsonRoundTrip() {
        val s = UserSettings("Ann", IcStatus.Busy, "work")
        val back = SettingsJsonCodec.decode(SettingsJsonCodec.encode(s))!!
        assertEquals("Ann", back.displayName)
        assertEquals(IcStatus.Busy, back.status)
        assertEquals("work", back.statusText)
    }

    @Test
    fun persistentSurvivesReload() {
        val disk = object : SettingsPersistence {
            var raw: UserSettings? = null
            override fun load() = raw
            override fun save(settings: UserSettings) {
                raw = settings
            }
        }
        val a = PersistentSettingsStore(disk)
        a.update { it.copy(displayName = "Bob", status = IcStatus.Na) }
        val b = PersistentSettingsStore(disk)
        assertEquals("Bob", b.get().displayName)
        assertEquals(IcStatus.Na, b.get().status)
    }
}
