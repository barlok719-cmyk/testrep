package icq.contacts

import icq.i18n.AppLocale
import icq.theme.IcStatus

/**
 * How we treat this contact for messaging.
 * - Accepted: normal chat
 * - PendingIncoming: they wrote first — need «Continue» before they can write more
 * - PendingOutgoing: we wrote first — waiting for them (locally enforced on mock)
 * - Blocked: no send/receive
 */
enum class ContactTrust {
    Accepted,
    PendingIncoming,
    PendingOutgoing,
    Blocked,
}

data class Contact(
    val id: String,
    val displayName: String,
    val uin: String,
    val status: IcStatus,
    val statusText: String = "",
    val unread: Int = 0,
    val trust: ContactTrust = ContactTrust.Accepted,
    val groupId: String = "general",
)

data class ContactGroup(
    val id: String,
    val title: String,
    val contacts: List<Contact>,
    val expanded: Boolean = true,
)

object FakeRoster {
    fun groups(locale: AppLocale): List<ContactGroup> {
        val general = if (locale == AppLocale.Ru) "Общие" else "General"
        val work = if (locale == AppLocale.Ru) "Работа" else "Work"
        val offline = if (locale == AppLocale.Ru) "Не в сети" else "Offline"
        fun st(ru: String, en: String) = if (locale == AppLocale.Ru) ru else en

        return listOf(
            ContactGroup(
                id = "general",
                title = general,
                contacts = listOf(
                    Contact("1", "Alice", "123456789", IcStatus.Available, st("В сети", "Online"), groupId = "general"),
                    Contact("2", "Bob", "234567890", IcStatus.Away, st("Отошёл 20 мин", "Away 20 min"), groupId = "general"),
                    Contact("3", "Carol", "345678901", IcStatus.Busy, st("Занят", "Busy"), groupId = "general"),
                    Contact("4", "Dave", "456789012", IcStatus.Sick, st("Болею", "Sick"), groupId = "general"),
                ),
            ),
            ContactGroup(
                id = "work",
                title = work,
                contacts = listOf(
                    Contact("5", "Eve", "567890123", IcStatus.AtWork, st("На работе", "At work"), groupId = "work"),
                    Contact("6", "Frank", "678901234", IcStatus.Offline, st("Вчера", "Yesterday"), groupId = "work"),
                    Contact("7", "Grace", "789012345", IcStatus.Meeting, st("Встреча", "Meeting"), groupId = "work"),
                ),
            ),
            ContactGroup(
                id = "offline",
                title = offline,
                contacts = listOf(
                    Contact("8", "Hank", "890123456", IcStatus.Offline, groupId = "offline"),
                    Contact("9", "Ivy", "901234567", IcStatus.Depression, st("Скучаю", "Depressed"), groupId = "offline"),
                    Contact("10", "Jack", "112233445", IcStatus.Offline, unread = 2, groupId = "offline"),
                ),
            ),
        )
    }

    /** Known demo names by UIN for "lookup" when adding. */
    fun lookupName(uin: String, locale: AppLocale): String? {
        val all = groups(locale).flatMap { it.contacts }
        return all.find { it.uin == uin }?.displayName
    }
}
