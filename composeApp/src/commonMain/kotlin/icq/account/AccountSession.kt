package icq.account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.log.LogLocator
import icq.log.info

/**
 * Active user session holder (separate from [icq.net.NetworkSession]).
 * Network auth must not be the only place that "knows" the user.
 */
object AccountSession {
    private val log get() = LogLocator.logger

    var service: AccountService = MockAccountService()
        private set

    var current by mutableStateOf<UserSession?>(null)
        private set

    val isLoggedIn: Boolean get() = current != null
    val publicUin: String? get() = current?.account?.publicUin
    val internalId: String? get() = current?.account?.internalId

    /** Replace service (tests / future RealAccountService). */
    fun use(service: AccountService) {
        this.service = service
        current = null
    }

    suspend fun login(uin: String, password: String): AccountResult<UserSession> {
        val result = service.login(uin, password)
        if (result is AccountResult.Ok) {
            current = result.value
            log.info("AccountSession", "logged in", code = "ACC_OK", detail = result.value.account.publicUin)
        }
        return result
    }

    suspend fun register(uin: String, password: String, displayName: String = ""): AccountResult<UserSession> {
        val result = service.register(uin, password, displayName)
        if (result is AccountResult.Ok) current = result.value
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

    suspend fun logout() {
        service.logout(current?.token)
        current = null
        log.info("AccountSession", "cleared", code = "ACC_OUT")
    }

    fun listAccounts(): List<Account> = service.listAccounts()
}
