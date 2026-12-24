package icq.net

/**
 * Network implementation selection.
 * Chosen centrally via [ProtocolFactory] / [NetworkSession.useMode].
 *
 * - [PlainMock] — development & demo; no server; bounded by [MockConfig]
 * - [EncryptedLoopback] — in-process protocol / crypto / frame test; not a real connection
 * - [Real] — future server implementation (stub until backend is ready)
 */
enum class NetworkMode {
    /** Behavioral mock without crypto. Bounded by MockConfig. */
    PlainMock,

    /** AES-GCM + frames, in-process server. Not a real network connection. */
    EncryptedLoopback,

    /** Future real server. Same ChatProtocol contract; currently a stub. */
    Real,
}
