package icq.account

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockAccountServiceTest {

    @Test
    fun loginSeededDemoByUin() = runBlocking {
        val svc = MockAccountService(InMemorySessionStore())
        val r = svc.login("123456", "demo")
        assertIs<AccountResult.Ok<UserSession>>(r)
        assertEquals("123456", r.value.account.publicUin)
        assertTrue(r.value.account.internalId.startsWith("local-"))
        assertNotEquals(r.value.account.internalId, r.value.account.publicUin)
    }

    @Test
    fun loginSeededDemoByEmail() = runBlocking {
        val svc = MockAccountService(InMemorySessionStore())
        val r = svc.login("demo@zombiq.local", "demo")
        assertIs<AccountResult.Ok<UserSession>>(r)
        assertEquals("123456", r.value.account.publicUin)
        assertEquals("demo@zombiq.local", r.value.account.email)
    }

    @Test
    fun badPassword() = runBlocking {
        val svc = MockAccountService(InMemorySessionStore())
        val r = svc.login("123456", "wrong")
        assertIs<AccountResult.Err>(r)
        assertEquals("401", r.code)
    }

    @Test
    fun registerAssignsUinAndRestore() = runBlocking {
        val store = InMemorySessionStore()
        val svc = MockAccountService(store)
        val reg = svc.register("new.user@example.com", "secret", "New User")
        assertIs<AccountResult.Ok<UserSession>>(reg)
        assertTrue(reg.value.account.publicUin.isNotBlank())
        assertEquals("new.user@example.com", reg.value.account.email)
        assertEquals("New User", reg.value.account.displayName)
        val restored = svc.restoreSession()
        assertIs<AccountResult.Ok<UserSession>>(restored)
        assertEquals(reg.value.account.publicUin, restored.value.account.publicUin)
    }

    @Test
    fun listAccountsIncludesSeed() {
        val svc = MockAccountService(InMemorySessionStore())
        assertTrue(svc.listAccounts().size >= 3)
    }

    @Test
    fun internalIdDiffersFromUin() = runBlocking {
        val svc = MockAccountService(InMemorySessionStore())
        val r = svc.login("100001", "test")
        assertIs<AccountResult.Ok<UserSession>>(r)
        assertNotEquals(r.value.account.publicUin, r.value.account.internalId)
    }
}
