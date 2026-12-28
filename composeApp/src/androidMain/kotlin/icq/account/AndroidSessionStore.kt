package icq.account

import android.content.Context
import android.util.Log

/**
 * SharedPreferences session snapshot (token + account, no password).
 * Enough for "already logged in → splash → chats" after process death.
 */
class AndroidSessionStore(
    context: Context,
) : SessionStore {

    private val prefs = context.applicationContext
        .getSharedPreferences("zombiq_account_session", Context.MODE_PRIVATE)

    override fun load(): UserSession? {
        val tokenValue = prefs.getString(KEY_TOKEN, null) ?: return null
        val internalId = prefs.getString(KEY_INTERNAL, null) ?: return null
        val uin = prefs.getString(KEY_UIN, null) ?: return null
        val issued = prefs.getLong(KEY_ISSUED, 0L)
        val expires = prefs.getLong(KEY_EXPIRES, 0L)
        val email = prefs.getString(KEY_EMAIL, "") ?: ""
        val name = prefs.getString(KEY_NAME, "") ?: ""
        val created = prefs.getLong(KEY_CREATED, 0L)
        if (tokenValue.isBlank() || internalId.isBlank() || uin.isBlank()) return null
        val account = Account(
            internalId = internalId,
            publicUin = uin,
            email = email,
            displayName = name,
            createdAtMs = created,
        )
        val token = AuthToken(
            value = tokenValue,
            accountInternalId = internalId,
            issuedAtMs = issued,
            expiresAtMs = expires,
        )
        if (token.isExpired()) {
            Log.i("ZombiQ", "session expired — clear")
            clear()
            return null
        }
        return UserSession(account, token)
    }

    override fun save(session: UserSession) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token.value)
            .putString(KEY_INTERNAL, session.account.internalId)
            .putString(KEY_UIN, session.account.publicUin)
            .putLong(KEY_ISSUED, session.token.issuedAtMs)
            .putLong(KEY_EXPIRES, session.token.expiresAtMs)
            .putString(KEY_EMAIL, session.account.email)
            .putString(KEY_NAME, session.account.displayName)
            .putLong(KEY_CREATED, session.account.createdAtMs)
            .commit()
        Log.i("ZombiQ", "session saved uin=${session.account.publicUin}")
    }

    override fun clear() {
        prefs.edit().clear().commit()
        Log.i("ZombiQ", "session cleared")
    }

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_INTERNAL = "internal_id"
        const val KEY_UIN = "public_uin"
        const val KEY_ISSUED = "issued_at"
        const val KEY_EXPIRES = "expires_at"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "display_name"
        const val KEY_CREATED = "created_at"
    }
}
