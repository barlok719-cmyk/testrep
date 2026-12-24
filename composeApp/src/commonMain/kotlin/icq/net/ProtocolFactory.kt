package icq.net

/**
 * Central factory for protocol implementations.
 * UI and NetworkSession never construct Mock / Loopback / Real directly.
 *
 * Modes:
 * - [NetworkMode.PlainMock] — demo, no crypto, no real socket
 * - [NetworkMode.EncryptedLoopback] — in-process encrypted pipe (protocol test)
 * - [NetworkMode.Real] — future real server (stub for now)
 */
object ProtocolFactory {

    @Volatile
    var mockConfig: MockConfig = MockConfig.Default

    fun create(mode: NetworkMode): ChatProtocol = when (mode) {
        NetworkMode.PlainMock -> MockChatProtocol(mockConfig)
        NetworkMode.EncryptedLoopback -> EncryptedLoopbackProtocol()
        NetworkMode.Real -> RealChatProtocol()
    }
}
