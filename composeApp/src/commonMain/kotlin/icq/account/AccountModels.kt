package icq.account

/**
 * Account models (ТЗ §17).
 *
 * [Account.internalId] — opaque local/server id, never shown as primary public identity.
 * [Account.publicUin] — user-facing UIN (ICQ-style number), assigned at registration.
 * [Account.email] — login identity for registration / recovery.
 *
 * Passwords are never stored in [Account]. Tokens live in [AuthToken] / session store only.
 */
data class Account(
    val internalId: String,
    val publicUin: String,
    val email: String = "",
    val displayName: String = "",
    val createdAtMs: Long = 0L,
)

/**
 * Short-lived session token. Opaque to UI.
 * [expiresAtMs] = 0 means "no expiry tracked in mock".
 */
data class AuthToken(
    val value: String,
    val accountInternalId: String,
    val issuedAtMs: Long,
    val expiresAtMs: Long = 0L,
) {
    fun isExpired(nowMs: Long = currentTimeMs()): Boolean =
        expiresAtMs > 0L && nowMs >= expiresAtMs
}

data class UserSession(
    val account: Account,
    val token: AuthToken,
)

sealed class AccountResult<out T> {
    data class Ok<T>(val value: T) : AccountResult<T>()
    data class Err(val code: String, val message: String) : AccountResult<Nothing>()
}

/** Simple epoch millis without android dependency. */
expect fun currentTimeMs(): Long
