package icq.log

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

class InMemoryAppLogger(
    private val capacity: Int = 200,
    private val clockMs: () -> Long = { 0L },
) : AppLogger {

    private val buffer: SnapshotStateList<LogEntry> = mutableStateListOf()
    private var seq: Long = 1L

    override val entries: List<LogEntry>
        get() = buffer

    fun observable(): SnapshotStateList<LogEntry> = buffer

    override fun log(
        level: LogLevel,
        where: String,
        message: String,
        code: String?,
        detail: String?,
    ) {
        val entry = LogEntry(
            id = seq++,
            timeMs = clockMs(),
            level = level,
            where = where,
            message = message,
            code = code,
            detail = detail,
        )
        buffer.add(entry)
        while (buffer.size > capacity) {
            buffer.removeAt(0)
        }
    }

    override fun clear() {
        buffer.clear()
    }
}
