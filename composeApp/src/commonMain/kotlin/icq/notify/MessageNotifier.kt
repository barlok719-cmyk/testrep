package icq.notify

/**
 * System tray notifications for incoming messages when the app is backgrounded.
 * Local only — RuStore Push / FCM are a separate server-backed step.
 */
interface MessageNotifier {
    fun notifyIncoming(contactId: String, contactName: String, text: String)
    fun cancelAll() = Unit
}

object NoOpMessageNotifier : MessageNotifier {
    override fun notifyIncoming(contactId: String, contactName: String, text: String) = Unit
}

object MessageNotifierLocator {
    @Volatile
    var notifier: MessageNotifier = NoOpMessageNotifier

    fun install(notifier: MessageNotifier) {
        this.notifier = notifier
    }
}
