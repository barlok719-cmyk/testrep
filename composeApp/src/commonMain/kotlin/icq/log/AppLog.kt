package icq.log

enum class LogLevel {
    Debug,
    Info,
    Warn,
    Error,
}

/**
 * One log line. [code] — e.g. HTTP 502 or CHAT_EMPTY.
 * [where] — place: ChatScreen.send, MessageStore, AdsManager.refresh.
 */
data class LogEntry(
    val id: Long,
    val timeMs: Long,
    val level: LogLevel,
    val where: String,
    val message: String,
    val code: String? = null,
    val detail: String? = null,
) {
    fun format(): String {
        val codePart = code?.let { " [$it]" }.orEmpty()
        val detailPart = detail?.let { " | $it" }.orEmpty()
        return "${level.name} · $where$codePart: $message$detailPart"
    }
}

interface AppLogger {
    val entries: List<LogEntry>
    fun log(
        level: LogLevel,
        where: String,
        message: String,
        code: String? = null,
        detail: String? = null,
    )
    fun clear()
}

fun AppLogger.debug(where: String, message: String, code: String? = null, detail: String? = null) =
    log(LogLevel.Debug, where, message, code, detail)

fun AppLogger.info(where: String, message: String, code: String? = null, detail: String? = null) =
    log(LogLevel.Info, where, message, code, detail)

fun AppLogger.warn(where: String, message: String, code: String? = null, detail: String? = null) =
    log(LogLevel.Warn, where, message, code, detail)

fun AppLogger.error(where: String, message: String, code: String? = null, detail: String? = null) =
    log(LogLevel.Error, where, message, code, detail)

fun AppLogger.httpError(where: String, status: Int, message: String, detail: String? = null) =
    error(where, message, code = status.toString(), detail = detail)
