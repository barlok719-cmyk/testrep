package icq.chat

/**
 * Currently visible chat contact id (null = not in a chat screen).
 * Used to choose full incoming sound vs short in-chat tick.
 */
object ActiveChat {
    @Volatile
    var contactId: String? = null
}
