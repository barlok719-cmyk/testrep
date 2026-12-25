package icq.account

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockAccountServiceTest {

    @Test
    fun loginSeededDemo() = runBlocking {
        val svc = MockAccountService(InMemoryTokenStore())
        val r = svc.login("123456", "demo")
        assertIs<AccountResult.Ok<UserSession>>(r)
        assertEquals("123456", r.value.account.publicUin)
        assertTrue(r.value.account.internalId.startsWith("local-"))
        assertNotEquals(r.value.account.internalId, r.value.account.publicUin)
    }

    @Test
    fun badPassword() = runBlocking {
        val svc = MockAccountService(InMemoryTokenStore())
        val r = svc.login("123456", "wrong")
        assertIs<AccountResult.Err>(r)
        assertEquals("401", r.code)
    }

    @Test
    fun registerAndRestore() = runBlocking {
        val store = InMemoryTokenStore()
        val svc = MockAccountService(store)
        val reg = svc.register("555001", "secret", "New User")
        assertIs<AccountResult.Ok<UserSession>>(reg)
        val restored = svc.restoreSession()
        assertIs<AccountResult.Ok<UserSession>>(restored)
        assertEquals("555001", restored.value.account.publicUin)
    }

    @Test
    fun listAccountsIncludesSeed() {
        val svc = MockAccountService(InMemoryTokenStore())
        assertTrue(svc.listAccounts().size >= 3)
    }

    @Test
    fun internalIdDiffersFromUin() = runBlocking {
        val svc = MockAccountService(InMemoryTokenStore())
        val r = svc.login("100001", "test")
        assertIs<AccountResult.Ok<UserSession>>(r)
        assertNotEquals(r.value.account.publicUin, r.value.account.internalId)
    }
}
