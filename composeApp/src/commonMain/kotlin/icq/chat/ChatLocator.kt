package icq.chat

/**
 * App-wide chat store (same idea as AdsLocator).
 * Replace with DI later; keeps screens free of construction details.
 */
object ChatLocator {
    val messages: InMemoryMessageStore = InMemoryMessageStore()
}
