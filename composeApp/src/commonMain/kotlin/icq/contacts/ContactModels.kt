package icq.contacts

import icq.theme.IcStatus

data class Contact(
    val id: String,
    val displayName: String,
    val uin: String,
    val status: IcStatus,
    val statusText: String = "",
    val unread: Int = 0,
)

data class ContactGroup(
    val id: String,
    val title: String,
    val contacts: List<Contact>,
    val expanded: Boolean = true,
)

/** Demo roster for UI parity work (no network). */
object FakeRoster {
    val groups: List<ContactGroup> = listOf(
        ContactGroup(
            id = "general",
            title = "General",
            contacts = listOf(
                Contact("1", "Alice", "123456789", IcStatus.Available, "Online"),
                Contact("2", "Bob", "234567890", IcStatus.Away, "Away 20 min"),
                Contact("3", "Carol", "345678901", IcStatus.Busy, "Busy"),
                Contact("4", "Dave", "456789012", IcStatus.Na, "N/A"),
            ),
        ),
        ContactGroup(
            id = "work",
            title = "Work",
            contacts = listOf(
                Contact("5", "Eve", "567890123", IcStatus.Available, "At desk"),
                Contact("6", "Frank", "678901234", IcStatus.Offline, "Last: yesterday"),
                Contact("7", "Grace", "789012345", IcStatus.Away, "Meeting"),
            ),
        ),
        ContactGroup(
            id = "offline",
            title = "Offline",
            contacts = listOf(
                Contact("8", "Hank", "890123456", IcStatus.Offline),
                Contact("9", "Ivy", "901234567", IcStatus.Offline),
                Contact("10", "Jack", "112233445", IcStatus.Offline, unread = 2),
            ),
        ),
    )

    fun contactById(id: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }
}
