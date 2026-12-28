package icq.notify

/** True while the UI process is in the foreground (resumed). */
object AppForeground {
    @Volatile
    var isForeground: Boolean = true
}
