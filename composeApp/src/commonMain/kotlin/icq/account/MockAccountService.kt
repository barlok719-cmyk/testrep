package icq.account

import icq.log.LogLocator
import icq.log.info
import icq.log.warn
import kotlin.random.Random

/**
 * Dev-only account service (ТЗ §17.7).
 * Registration: email + password → system assigns public UIN.
 * Login: UIN or email + password.
 * No real mail server; passwords stored only as demo hashes in memory.
 */
class MockAccountService(
    private val tokenStore: TokenStore = InMemoryTokenStore(),
) : AccountService {

    private val log get() = LogLocator.logger

    private data class Record(
        var account: Account,
        var passwordHash: String,
    )

    private val byUin = linkedMapOf<String, Record>()
    private val byEmail = linkedMapOf<String, Record>()
    private val byInternal = linkedMapOf<String, Record>()

    init {
        seed(email = "demo@zombiq.local", uin = "123456", password = "demo", name = "Demo User")
        seed(email = "alice@test.local", uin = "100001", password = "test", name = "Test Alice")
        seed(email = "bob@test.local", uin = "100002", password = "test", name = "Test Bob")
    }

    private fun seed(email: String, uin: String, password: String, name: String) {
        val acc = Account(
            internalId = "local-$uin",
            publicUin = uin,
            email = email.lowercase(),
            displayName = name,
            createdAtMs = currentTimeMs(),
        )
        val rec = Record(acc, hashPassword(password, acc.internalId))
        byUin[uin] = rec
        byEmail[acc.email] = rec
        byInternal[acc.internalId] = rec
    }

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
            expiresAtMs = now + 7L * 24 * 60 * 60 * 1000,
        )
    }

    private fun allocateUin(): String {
        repeat(40) {
            val uin = Random.nextInt(100_000, 9_999_999).toString()
            if (!byUin.containsKey(uin)) return uin
        }
        return "9${currentTimeMs() % 1000000}"
    }

    private fun index(rec: Record) {
        byUin[rec.account.publicUin] = rec
        if (rec.account.email.isNotBlank()) byEmail[rec.account.email.lowercase()] = rec
        byInternal[rec.account.internalId] = rec
    }

    private fun findByLogin(login: String): Record? {
        val key = login.trim()
        if (key.isEmpty()) return null
        byUin[key]?.let { return it }
        return byEmail[key.lowercase()]
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): AccountResult<UserSession> {
        val em = email.trim().lowercase()
        if (em.isEmpty() || !em.contains("@") || em.startsWith("@") || em.endsWith("@")) {
            return AccountResult.Err("400", "Укажите корректный email")
        }
        if (password.length < 4) {
            return AccountResult.Err("400", "Пароль не короче 4 символов")
        }
        if (byEmail.containsKey(em)) {
            return AccountResult.Err("409", "Этот email уже зарегистрирован")
        }
        val uin = allocateUin()
        val name = displayName.trim().ifBlank { em.substringBefore("@") }
        val internal = "local-$uin-${Random.nextInt(1000, 9999)}"
        val acc = Account(
            internalId = internal,
            publicUin = uin,
            email = em,
            displayName = name,
            createdAtMs = currentTimeMs(),
        )
        val rec = Record(acc, hashPassword(password, internal))
        index(rec)
        val token = issueToken(acc)
        tokenStore.save(token)
        log.info("MockAccount", "registered", code = "ACC_REG", detail = "uin=$uin email=$em")
        return AccountResult.Ok(UserSession(acc, token))
    }

    override suspend fun login(login: String, password: String): AccountResult<UserSession> {
        val rec = findByLogin(login)
            ?: return AccountResult.Err("401", "Неверный логин или пароль")
        val hash = hashPassword(password, rec.account.internalId)
        if (hash != rec.passwordHash) {
            log.warn("MockAccount", "bad password", code = "ACC_BAD_PW")
            return AccountResult.Err("401", "Неверный логин или пароль")
        }
        val token = issueToken(rec.account)
        tokenStore.save(token)
        log.info("MockAccount", "login ok", code = "ACC_LOGIN", detail = rec.account.publicUin)
        return AccountResult.Ok(UserSession(rec.account, token))
    }

    override suspend fun logout(token: AuthToken?): AccountResult<Unit> {
        tokenStore.clear()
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

    override suspend fun updateProfile(displayName: String): AccountResult<Account> {
        val token = tokenStore.load()
            ?: return AccountResult.Err("401", "Нет сессии")
        val rec = byInternal[token.accountInternalId]
            ?: return AccountResult.Err("404", "Аккаунт не найден")
        val name = displayName.trim()
        if (name.isEmpty()) return AccountResult.Err("400", "Имя не может быть пустым")
        rec.account = rec.account.copy(displayName = name)
        index(rec)
        return AccountResult.Ok(rec.account)
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): AccountResult<Unit> {
        val token = tokenStore.load()
            ?: return AccountResult.Err("401", "Нет сессии")
        val rec = byInternal[token.accountInternalId]
            ?: return AccountResult.Err("404", "Аккаунт не найден")
        if (hashPassword(currentPassword, rec.account.internalId) != rec.passwordHash) {
            return AccountResult.Err("401", "Текущий пароль неверен")
        }
        if (newPassword.length < 4) {
            return AccountResult.Err("400", "Новый пароль не короче 4 символов")
        }
        rec.passwordHash = hashPassword(newPassword, rec.account.internalId)
        return AccountResult.Ok(Unit)
    }
}
