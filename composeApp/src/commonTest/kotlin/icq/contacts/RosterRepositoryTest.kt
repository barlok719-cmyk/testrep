package icq.contacts

import icq.i18n.AppLocale
import icq.theme.IcStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RosterRepositoryTest {

    @Test
    fun loadDemo_hasContacts() {
        val repo = InMemoryRosterRepository()
        repo.loadDemo(AppLocale.En)
        assertTrue(repo.allContacts().isNotEmpty())
        assertNotNull(repo.contactById("1"))
    }

    @Test
    fun updatePresence_changesContact() {
        val repo = InMemoryRosterRepository()
        repo.loadDemo(AppLocale.Ru)
        repo.updatePresence("1", IcStatus.Away, "отошёл")
        val c = repo.contactById("1")
        assertEquals(IcStatus.Away, c?.status)
        assertEquals("отошёл", c?.statusText)
    }

    @Test
    fun clear_empties() {
        val repo = InMemoryRosterRepository()
        repo.loadDemo(AppLocale.Ru)
        repo.clear()
        assertEquals(0, repo.allContacts().size)
    }
}
