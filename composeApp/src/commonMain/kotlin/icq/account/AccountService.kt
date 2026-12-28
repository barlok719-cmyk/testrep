package icq.account

/**
 * Unified account contract (ТЗ §17).
 * UI depends on this interface — Real backend implements the same methods later.
 */
interface AccountService {
    /**
     * Register with email + password. Server/Mock assigns [Account.publicUin].
     * Email verification can be added later without changing the UI shape.
     */
    suspend fun register(
        email: String,
        password: String,
        displayName: String = "",
    ): AccountResult<UserSession>

    /**
     * Login by public UIN **or** email + password.
     */
    suspend fun login(login: String, password: String): AccountResult<UserSession>

    suspend fun logout(token: AuthToken?): AccountResult<Unit>

    suspend fun restoreSession(): AccountResult<UserSession>

    fun listAccounts(): List<Account>

    suspend fun switchAccount(internalId: String): AccountResult<UserSession>

    /** Update display name for the active account. */
    suspend fun updateProfile(displayName: String): AccountResult<Account>

    /** Change password (requires current password). */
    suspend fun changePassword(currentPassword: String, newPassword: String): AccountResult<Unit>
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
        this.token = null
    }
}
