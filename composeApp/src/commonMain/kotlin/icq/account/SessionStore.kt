package icq.account

/**
 * Persists the last successful [UserSession] across process restarts.
 * Does **not** store passwords.
 */
interface SessionStore {
    fun load(): UserSession?
    fun save(session: UserSession)
    fun clear()
}

class InMemorySessionStore : SessionStore {
    private var session: UserSession? = null
    override fun load(): UserSession? = session
    override fun save(session: UserSession) {
        this.session = session
    }
    override fun clear() {
        session = null
    }
}

/**
 * Adapts [SessionStore] to legacy [TokenStore] for code that only needs the token.
 */
class SessionTokenStoreAdapter(
    private val sessions: SessionStore,
) : TokenStore {
    override fun load(): AuthToken? = sessions.load()?.token
    override fun save(token: AuthToken) {
        val existing = sessions.load()
        if (existing != null && existing.token.accountInternalId == token.accountInternalId) {
            sessions.save(existing.copy(token = token))
        }
        // If no account snapshot, cannot save token alone usefully
    }
    override fun clear() = sessions.clear()
}
