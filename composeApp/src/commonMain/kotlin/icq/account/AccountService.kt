package icq.account

/**
 * Unified account contract (ТЗ §17).
 * UI and network must depend on this interface, not on Mock/Real details.
 *
 * Real backend can implement the same methods (REST later) without rewriting SignIn UI.
 */
interface AccountService {
    /** Register a new account. Password is not persisted in plaintext by Mock. */
    suspend fun register(
        publicUin: String,
        password: String,
        displayName: String = "",
    ): AccountResult<UserSession>

    /** Authorize existing account; returns session with token. */
    suspend fun login(publicUin: String, password: String): AccountResult<UserSession>

    /** Invalidate token / local session. Does not wipe message history. */
    suspend fun logout(token: AuthToken?): AccountResult<Unit>

    /** Restore session after process restart if a valid token was stored. */
    suspend fun restoreSession(): AccountResult<UserSession>

    /** All accounts known locally (multi-account prep). */
    fun listAccounts(): List<Account>

    /** Switch active account without full re-register (multi-account prep). */
    suspend fun switchAccount(internalId: String): AccountResult<UserSession>
}

/**
 * Stores auth tokens without embedding passwords.
 * Platform implementations may use EncryptedSharedPreferences / Keychain later.
 */
interface TokenStore {
    fun load(): AuthToken?
    fun save(token: AuthToken)
    fun clear()
}

class InMemoryTokenStore : TokenStore {
    private var token: AuthToken? = null
    override fun load(): AuthToken? = token
    override fun save(token: AuthToken) {
        this.token = token
    }
    override fun clear() {
        token = null
    }
}
