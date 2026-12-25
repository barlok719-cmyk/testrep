package icq.account

import icq.log.LogLocator
import icq.log.info
import icq.log.warn
import kotlin.random.Random

/**
 * Dev-only account service (ТЗ §17.7).
 *
 * - No real server
 * - Test accounts created on the fly
 * - Passwords kept only as irreversible demo hashes in memory (not written as plaintext)
 * - Not a production auth system
 *
 * Wire production [AccountService] with the same interface when backend exists.
 */
class MockAccountService(
    private val tokenStore: TokenStore = InMemoryTokenStore(),
) : AccountService {

    private val log get() = LogLocator.logger

    private data class Record(
        val account: Account,
        val passwordHash: String,
    )

    private val byUin = linkedMapOf<String, Record>()
    private val byInternal = linkedMapOf<String, Record>()

    init {
        // Seed demo accounts — passwords are demo only
        seed("123456", "demo", "Demo User")
        seed("100001", "test", "Test Alice")
        seed("100002", "test", "Test Bob")
    }

    private fun seed(uin: String, password: String, name: String) {
        val acc = Account(
            internalId = "local-${uin}",
            publicUin = uin,
            displayName = name,
            createdAtMs = currentTimeMs(),
        )
        val rec = Record(acc, hashPassword(password, acc.internalId))
        byUin[uin] = rec
        byInternal[acc.internalId] = rec
    }

    /**
     * Demo hash: NOT real cryptography for production.
     * Only ensures we never keep the raw password string on the Record.
     */
    private fun hashPassword(password: String, salt: String): String {
        var h = 17
        val mixed = "$salt|$password|zombiq-mock"
        for (c in mixed) h = h * 31 + c.code
        return "h-${h.toUInt()}-${password.length}"
    }

    private fun issueToken(account: Account): AuthToken {
        val now = currentTimeMs()
        return AuthToken(
            value = "mock-tok-${account.internalId}-${Random.nextInt(10000, 99999)}",
            accountInternalId = account.internalId,
            issuedAtMs = now,
            expiresAtMs = now + 7L * 24 * 60 * 60 * 1000, // 7 days mock
        )
    }

    override suspend fun register(
        publicUin: String,
        password: String,
        displayName: String,
    ): AccountResult<UserSession> {
        val uin = publicUin.trim()
        if (uin.isEmpty()) return AccountResult.Err("400", "UIN пуст")
        if (password.isEmpty()) return AccountResult.Err("400", "Пароль пуст")
        if (byUin.containsKey(uin)) return AccountResult.Err("409", "UIN уже занят")

        val acc = Account(
            internalId = "local-${uin}-${Random.nextInt(1000, 9999)}",
            publicUin = uin,
            displayName = displayName.ifBlank { uin },
            createdAtMs = currentTimeMs(),
        )
        val rec = Record(acc, hashPassword(password, acc.internalId))
        byUin[uin] = rec
        byInternal[acc.internalId] = rec
        val token = issueToken(acc)
        tokenStore.save(token)
        log.info("MockAccount", "register ok", code = "ACC_REG", detail = uin)
        return AccountResult.Ok(UserSession(acc, token))
    }

    override suspend fun login(publicUin: String, password: String): AccountResult<UserSession> {
        val uin = publicUin.trim()
        if (uin.isEmpty() || password.isEmpty()) {
            return AccountResult.Err("400", "UIN и пароль обязательны")
        }
        val rec = byUin[uin]
        if (rec == null) {
            // Auto-provision demo account on first login (convenient for Loopback/Mock)
            return register(uin, password, displayName = uin)
        }
        val expect = hashPassword(password, rec.account.internalId)
        if (expect != rec.passwordHash) {
            log.warn("MockAccount", "bad password", code = "ACC_BAD_PASS", detail = uin)
            return AccountResult.Err("401", "Неверный пароль")
        }
        val token = issueToken(rec.account)
        tokenStore.save(token)
        log.info("MockAccount", "login ok", code = "ACC_LOGIN", detail = uin)
        return AccountResult.Ok(UserSession(rec.account, token))
    }

    override suspend fun logout(token: AuthToken?): AccountResult<Unit> {
        tokenStore.clear()
        log.info("MockAccount", "logout", code = "ACC_LOGOUT")
        return AccountResult.Ok(Unit)
    }

    override suspend fun restoreSession(): AccountResult<UserSession> {
        val token = tokenStore.load()
            ?: return AccountResult.Err("401", "Нет сохранённой сессии")
        if (token.isExpired()) {
            tokenStore.clear()
            return AccountResult.Err("401", "Сессия истекла")
        }
        val rec = byInternal[token.accountInternalId]
            ?: return AccountResult.Err("401", "Аккаунт не найден")
        return AccountResult.Ok(UserSession(rec.account, token))
    }

    override fun listAccounts(): List<Account> = byInternal.values.map { it.account }

    override suspend fun switchAccount(internalId: String): AccountResult<UserSession> {
        val rec = byInternal[internalId]
            ?: return AccountResult.Err("404", "Аккаунт не найден")
        val token = issueToken(rec.account)
        tokenStore.save(token)
        return AccountResult.Ok(UserSession(rec.account, token))
    }
}
