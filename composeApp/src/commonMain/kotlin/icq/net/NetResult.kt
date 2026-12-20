package icq.net

sealed class NetResult<out T> {
    data class Ok<T>(val value: T) : NetResult<T>()
    data class Err(
        val code: String,
        val message: String,
        val detail: String? = null,
    ) : NetResult<Nothing>()
}

enum class ConnectionState {
    Disconnected,
    Connecting,
    Connected,
    Error,
}
