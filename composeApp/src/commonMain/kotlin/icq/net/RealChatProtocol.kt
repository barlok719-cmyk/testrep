package icq.net

/**
 * Stub for future real network implementation.
 * Implements the same [ChatProtocol] contract so UI does not change
 * when Mock / Loopback is replaced with a real server.
 *
 * Not connected to any host. All operations return explicit errors.
 */
class RealChatProtocol : ChatProtocol {

    private var listener: ((ProtocolEvent) -> Unit)? = null

    override fun setListener(listener: ((ProtocolEvent) -> Unit)?) {
        this.listener = listener
    }

    override suspend fun login(uin: String, password: String): NetResult<Unit> {
        val err = NetResult.Err(
            code = "REAL_NOT_IMPLEMENTED",
            message = "Real network is not configured yet",
            detail = "uin=${uin.ifBlank { "(empty)" }}",
        )
        listener?.invoke(
            ProtocolEvent.AuthFail(err.code, err.message),
        )
        return err
    }

    override fun logout() {
        // no-op: no live connection
    }

    override suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit> {
        return NetResult.Err(
            code = "REAL_NOT_IMPLEMENTED",
            message = "Real network is not configured yet",
            detail = "contactId=$contactId clientMsgId=$clientMsgId",
        )
    }
}
