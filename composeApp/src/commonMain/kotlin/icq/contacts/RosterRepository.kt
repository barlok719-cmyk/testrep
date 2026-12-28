package icq.contacts

import icq.i18n.AppLocale
import icq.theme.IcStatus

interface RosterRepository {
    fun groups(): List<ContactGroup>
    fun setGroups(groups: List<ContactGroup>)
    fun allContacts(): List<Contact>
    fun contactById(id: String): Contact?
    fun contactByUin(uin: String): Contact?
    fun updatePresence(contactId: String, status: IcStatus, statusText: String = "")
    fun loadDemo(locale: AppLocale = AppLocale.Ru)
    fun clear()

    /** Add or update contact in [groupId]. Returns the contact. */
    fun addContact(
        uin: String,
        displayName: String,
        groupId: String = "general",
        trust: ContactTrust = ContactTrust.Accepted,
        status: IcStatus = IcStatus.Offline,
    ): Contact

    fun removeContact(contactId: String)
    fun setTrust(contactId: String, trust: ContactTrust)
    fun setUnread(contactId: String, unread: Int)
    fun blockedContacts(): List<Contact>
    fun ensureDefaultGroups(locale: AppLocale)
}

class InMemoryRosterRepository : RosterRepository {
    private var groups: List<ContactGroup> = FakeRoster.groups(AppLocale.Ru)
    private var locale: AppLocale = AppLocale.Ru

    override fun groups(): List<ContactGroup> = groups

    override fun setGroups(groups: List<ContactGroup>) {
        this.groups = groups
    }

    override fun allContacts(): List<Contact> = groups.flatMap { it.contacts }

    override fun contactById(id: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }

    override fun contactByUin(uin: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.uin == uin }

    override fun updatePresence(contactId: String, status: IcStatus, statusText: String) {
        mutateContact(contactId) { c ->
            c.copy(status = status, statusText = statusText.ifBlank { c.statusText })
        }
    }

    override fun loadDemo(locale: AppLocale) {
        this.locale = locale
        groups = FakeRoster.groups(locale)
    }

    override fun clear() {
        groups = emptyList()
    }

    override fun ensureDefaultGroups(locale: AppLocale) {
        this.locale = locale
        if (groups.isEmpty()) {
            groups = listOf(
                ContactGroup("general", if (locale == AppLocale.Ru) "Общие" else "General", emptyList()),
                ContactGroup("work", if (locale == AppLocale.Ru) "Работа" else "Work", emptyList()),
                ContactGroup("offline", if (locale == AppLocale.Ru) "Не в сети" else "Offline", emptyList()),
            )
        }
    }

    override fun addContact(
        uin: String,
        displayName: String,
        groupId: String,
        trust: ContactTrust,
        status: IcStatus,
    ): Contact {
        val existing = contactByUin(uin)
        if (existing != null) {
            // Move / update
            removeContact(existing.id)
            val updated = existing.copy(
                displayName = displayName.ifBlank { existing.displayName },
                groupId = groupId,
                trust = trust,
                status = status,
            )
            putInGroup(updated, groupId)
            return updated
        }
        val id = "c-$uin"
        val contact = Contact(
            id = id,
            displayName = displayName.ifBlank { "UIN $uin" },
            uin = uin,
            status = status,
            trust = trust,
            groupId = groupId,
        )
        putInGroup(contact, groupId)
        return contact
    }

    override fun removeContact(contactId: String) {
        groups = groups.map { g ->
            g.copy(contacts = g.contacts.filterNot { it.id == contactId })
        }
    }

    override fun setTrust(contactId: String, trust: ContactTrust) {
        mutateContact(contactId) { it.copy(trust = trust) }
    }

    override fun setUnread(contactId: String, unread: Int) {
        mutateContact(contactId) { it.copy(unread = unread.coerceAtLeast(0)) }
    }

    override fun blockedContacts(): List<Contact> =
        allContacts().filter { it.trust == ContactTrust.Blocked }

    private fun putInGroup(contact: Contact, groupId: String) {
        ensureGroupExists(groupId)
        groups = groups.map { g ->
            if (g.id == groupId) {
                g.copy(contacts = g.contacts.filterNot { it.id == contact.id } + contact.copy(groupId = groupId))
            } else {
                g.copy(contacts = g.contacts.filterNot { it.id == contact.id })
            }
        }
    }

    private fun ensureGroupExists(groupId: String) {
        if (groups.any { it.id == groupId }) return
        val title = when (groupId) {
            "work" -> if (locale == AppLocale.Ru) "Работа" else "Work"
            "offline" -> if (locale == AppLocale.Ru) "Не в сети" else "Offline"
            else -> if (locale == AppLocale.Ru) "Общие" else "General"
        }
        groups = groups + ContactGroup(groupId, title, emptyList())
    }

    private fun mutateContact(contactId: String, transform: (Contact) -> Contact) {
        groups = groups.map { g ->
            g.copy(contacts = g.contacts.map { c -> if (c.id == contactId) transform(c) else c })
        }
    }
}

object RosterLocator {
    var repository: RosterRepository = InMemoryRosterRepository()
}
