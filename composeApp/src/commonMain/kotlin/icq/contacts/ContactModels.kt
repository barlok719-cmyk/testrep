package icq.contacts

import icq.i18n.AppLocale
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

/**
 * Demo seed data only. Prefer [RosterRepository] / [RosterLocator] at runtime.
 * Protocols and UI should not depend on this object long-term.
 */
object FakeRoster {
    fun groups(locale: AppLocale): List<ContactGroup> {
        val general = if (locale == AppLocale.Ru) "Общие" else "General"
        val work = if (locale == AppLocale.Ru) "Работа" else "Work"
        val offline = if (locale == AppLocale.Ru) "Не в сети" else "Offline"
        fun st(s: IcStatus, ru: String, en: String) =
            if (locale == AppLocale.Ru) ru else en

        return listOf(
            ContactGroup(
                id = "general",
                title = general,
                contacts = listOf(
                    Contact("1", "Alice", "123456789", IcStatus.Available, st(IcStatus.Available, "В сети", "Online")),
                    Contact("2", "Bob", "234567890", IcStatus.Away, st(IcStatus.Away, "Отошёл 20 мин", "Away 20 min")),
                    Contact("3", "Carol", "345678901", IcStatus.Busy, st(IcStatus.Busy, "Занят", "Busy")),
                    Contact("4", "Dave", "456789012", IcStatus.Sick, st(IcStatus.Sick, "Болею", "Sick")),
                ),
            ),
            ContactGroup(
                id = "work",
                title = work,
                contacts = listOf(
                    Contact("5", "Eve", "567890123", IcStatus.AtWork, st(IcStatus.AtWork, "На работе", "At work")),
                    Contact("6", "Frank", "678901234", IcStatus.Offline, st(IcStatus.Offline, "Вчера", "Yesterday")),
                    Contact("7", "Grace", "789012345", IcStatus.Meeting, st(IcStatus.Meeting, "Встреча", "Meeting")),
                ),
            ),
            ContactGroup(
                id = "offline",
                title = offline,
                contacts = listOf(
                    Contact("8", "Hank", "890123456", IcStatus.Offline),
                    Contact("9", "Ivy", "901234567", IcStatus.Depression, st(IcStatus.Depression, "Скучаю", "Depressed")),
                    Contact("10", "Jack", "112233445", IcStatus.Offline, unread = 2),
                ),
            ),
        )
    }

    /** Default for non-UI bootstrap. */
    val groups: List<ContactGroup> get() = groups(AppLocale.Ru)

    fun contactById(id: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }
}
