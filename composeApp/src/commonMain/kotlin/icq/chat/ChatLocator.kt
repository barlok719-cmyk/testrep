package icq.chat

object ChatLocator {
    @Volatile
    private var store: MessageStore = InMemoryMessageStore()

    val messages: MessageStore
        get() = store

    fun install(messageStore: MessageStore) {
        store = messageStore
    }

    fun observable(contactId: String) =
        when (val s = store) {
            is InMemoryMessageStore -> s.observable(contactId)
            is PersistentMessageStore -> s.observable(contactId)
            else -> null
        }
}
