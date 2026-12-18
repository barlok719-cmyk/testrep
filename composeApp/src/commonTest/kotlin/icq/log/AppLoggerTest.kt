package icq.log

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppLoggerTest {

    @Test
    fun formatsWithCode() {
        val log = InMemoryAppLogger()
        log.httpError("NetClient.get", 502, "Сервер недоступен", detail = "url=/v1/roster")
        val line = log.entries.last().format()
        assertTrue("502" in line)
        assertTrue("NetClient.get" in line)
        assertTrue("Сервер недоступен" in line)
    }

    @Test
    fun ringBufferTrims() {
        val log = InMemoryAppLogger(capacity = 3)
        repeat(5) { log.info("T", "m$it") }
        assertEquals(3, log.entries.size)
        assertEquals("m2", log.entries.first().message)
    }
}
