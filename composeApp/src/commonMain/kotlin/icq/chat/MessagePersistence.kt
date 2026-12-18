package icq.chat

interface MessagePersistence {
    fun load(): Map<String, List<ChatMessage>>
    fun save(threads: Map<String, List<ChatMessage>>)
}

class NoOpMessagePersistence : MessagePersistence {
    override fun load(): Map<String, List<ChatMessage>> = emptyMap()
    override fun save(threads: Map<String, List<ChatMessage>>) = Unit
}
