package icq.net

/**
 * Single network contract for all implementations (Mock, Loopback, Real).
 *
 * UI never talks to this layer directly — only through [NetworkSession]
 * (or a future ViewModel). Implementations must:
 * - run background work off the UI thread
 * - cancel all jobs on [logout]
 * - not emit unbounded events
 * - use the same [ProtocolEvent] shapes
 *
 * Real Network must plug in through this interface without UI changes.
 */
interface ChatProtocol {
    /**
     * Authenticate. Implementations emit [ProtocolEvent.AuthOk] or [ProtocolEvent.AuthFail].
     */
    suspend fun login(uin: String, password: String): NetResult<Unit>

    /**
     * Tear down session: cancel coroutines, close pipes, clear listeners.
     * Must be idempotent and safe to call when already offline.
     */
    fun logout()

    /**
     * Send a text message. [clientMsgId] is client-generated unique id.
     * Success does not imply delivery — watch [ProtocolEvent.DeliveryAck].
     */
    suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit>

    /**
     * Register event listener. Passing null clears the listener.
     * Implementations must not retain listener after [logout].
     */
    fun setListener(listener: ((ProtocolEvent) -> Unit)?)
}
