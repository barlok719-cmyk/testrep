package icq.account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.log.LogLocator
import icq.log.info

/**
 * Active user session holder (separate from [icq.net.NetworkSession]).
 */
object AccountSession {
    private val log get() = LogLocator.logger

    var service: AccountService = MockAccountService()
        private set

    var current by mutableStateOf<UserSession?>(null)
        private set

    val isLoggedIn: Boolean get() = current != null
    val publicUin: String? get() = current?.account?.publicUin
    val email: String? get() = current?.account?.email?.takeIf { it.isNotBlank() }
    val displayName: String? get() = current?.account?.displayName?.takeIf { it.isNotBlank() }
    val internalId: String? get() = current?.account?.internalId

    fun use(service: AccountService) {
        this.service = service
        current = null
    }

    /** Install Mock backed by durable [SessionStore] (Android prefs). */
    fun installPersistent(sessionStore: SessionStore) {
        service = MockAccountService(sessionStore)
        current = null
    }

    suspend fun login(login: String, password: String): AccountResult<UserSession> {
        val result = service.login(login, password)
        if (result is AccountResult.Ok) {
            current = result.value
            log.info("AccountSession", "logged in", code = "ACC_OK", detail = result.value.account.publicUin)
        }
        return result
    }

    suspend fun register(email: String, password: String, displayName: String = ""): AccountResult<UserSession> {
        val result = service.register(email, password, displayName)
        if (result is AccountResult.Ok) {
            current = result.value
            log.info("AccountSession", "registered", code = "ACC_REG_OK", detail = result.value.account.publicUin)
        }
        return result
    }

    suspend fun restore(): AccountResult<UserSession> {
        val result = service.restoreSession()
        if (result is AccountResult.Ok) {
            current = result.value
            log.info("AccountSession", "restored", code = "ACC_RESTORE", detail = result.value.account.publicUin)
        }
        return result
    }

    suspend fun updateDisplayName(name: String): AccountResult<Account> {
        val result = service.updateProfile(name)
        if (result is AccountResult.Ok) {
            val session = current
            if (session != null) {
                current = session.copy(account = result.value)
            }
        }
        return result
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): AccountResult<Unit> =
        service.changePassword(currentPassword, newPassword)

    suspend fun logout() {
        service.logout(current?.token)
        current = null
        log.info("AccountSession", "cleared", code = "ACC_OUT")
    }

    fun listAccounts(): List<Account> = service.listAccounts()
}
