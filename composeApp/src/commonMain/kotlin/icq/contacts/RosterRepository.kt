package icq.contacts

import icq.i18n.AppLocale
import icq.theme.IcStatus

/**
 * Single source of contact list for UI and network layer.
 * Mock/demo seed and future server roster share this contract —
 * protocols must not hardcode [FakeRoster] in UI code paths.
 */
interface RosterRepository {
    fun groups(): List<ContactGroup>
    fun setGroups(groups: List<ContactGroup>)
    fun allContacts(): List<Contact>
    fun contactById(id: String): Contact?
    fun updatePresence(contactId: String, status: IcStatus, statusText: String = "")
    fun loadDemo(locale: AppLocale = AppLocale.Ru)
    fun clear()
}

/**
 * In-memory roster. Demo data comes from [FakeRoster] seed only.
 * Replace with server-backed implementation later without changing UI.
 */
class InMemoryRosterRepository : RosterRepository {
    private var groups: List<ContactGroup> = FakeRoster.groups(AppLocale.Ru)

    override fun groups(): List<ContactGroup> = groups

    override fun setGroups(groups: List<ContactGroup>) {
        this.groups = groups
    }

    override fun allContacts(): List<Contact> = groups.flatMap { it.contacts }

    override fun contactById(id: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }

    override fun updatePresence(contactId: String, status: IcStatus, statusText: String) {
        groups = groups.map { g ->
            g.copy(
                contacts = g.contacts.map { c ->
                    if (c.id == contactId) c.copy(status = status, statusText = statusText.ifBlank { c.statusText })
                    else c
                },
            )
        }
    }

    override fun loadDemo(locale: AppLocale) {
        groups = FakeRoster.groups(locale)
    }

    override fun clear() {
        groups = emptyList()
    }
}

object RosterLocator {
    var repository: RosterRepository = InMemoryRosterRepository()
}
