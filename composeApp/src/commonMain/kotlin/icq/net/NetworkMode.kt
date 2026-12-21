package icq.net

enum class NetworkMode {
    /** AES-GCM + frames, in-process server (default). */
    EncryptedLoopback,
    /** Behavioral mock without crypto. */
    PlainMock,
}
