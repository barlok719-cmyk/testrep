package icq.net

/**
 * Centralized, tunable limits for Mock protocol.
 * These limits apply only to Mock — not to Real Network.
 * Safe defaults prevent unbounded memory / task growth during demos.
 */
data class MockConfig(
    /** Max contacts returned / held by Mock roster. */
    val maxContacts: Int = 100,
    /** Max groups in Mock roster. */
    val maxGroups: Int = 20,
    /** Max seed messages per demo chat. */
    val maxDemoMessagesPerChat: Int = 200,
    /** Concurrent background jobs Mock may run (presence, delayed replies). */
    val maxConcurrentTasks: Int = 2,
    /** Cap on pending protocol events before drop-oldest. */
    val maxEventQueue: Int = 100,
    /** Max messages kept in Mock operational cache. */
    val maxCachedMessages: Int = 200,
    /** Interval range for presence ticks (ms). */
    val presenceIntervalMs: LongRange = 8_000L..15_000L,
    /** Whether Mock auto-generates reply messages after send. */
    val autoReplyEnabled: Boolean = true,
    /** Probability (0..100) of simulated server error on send. */
    val sendErrorPercent: Int = 10,
) {
    init {
        require(maxContacts > 0)
        require(maxGroups > 0)
        require(maxDemoMessagesPerChat > 0)
        require(maxConcurrentTasks >= 1)
        require(maxEventQueue > 0)
        require(maxCachedMessages > 0)
        require(sendErrorPercent in 0..100)
    }

    companion object {
        /** Production-safe demo defaults from architecture TZ 0.2.0. */
        val Default = MockConfig()

        /** Stricter limits for CI / unit tests. */
        val Test = MockConfig(
            maxContacts = 20,
            maxGroups = 5,
            maxDemoMessagesPerChat = 50,
            maxConcurrentTasks = 1,
            maxEventQueue = 20,
            maxCachedMessages = 50,
            presenceIntervalMs = 100L..200L,
            autoReplyEnabled = false,
            sendErrorPercent = 0,
        )
    }
}
