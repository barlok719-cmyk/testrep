package icq.net

sealed class NetResult<out T> {
    data class Ok<T>(val value: T) : NetResult<T>()
    data class Err(
        val code: String,
        val message: String,
        val detail: String? = null,
    ) : NetResult<Nothing>()
}

/**
 * Connection lifecycle states.
 * Stage 2 introduces Authenticating / Authenticated / Reconnecting.
 * NetworkSession still maps some of these; full lifecycle control is Stage 3.
 */
enum class ConnectionState {
    Disconnected,
    Connecting,
    Authenticating,
    Authenticated,
    Connected,
    Reconnecting,
    Error,
}
