package icq.chat

import android.content.Context
import java.io.File

class AndroidFileMessagePersistence(
    context: Context,
    fileName: String = "chat_history.json",
) : MessagePersistence {

    private val file: File = File(context.applicationContext.filesDir, fileName)

    override fun load(): Map<String, List<ChatMessage>> {
        if (!file.exists()) return emptyMap()
        val text = file.readText(Charsets.UTF_8)
        if (text.isBlank()) return emptyMap()
        return MessageJsonCodec.decode(text)
    }

    override fun save(threads: Map<String, List<ChatMessage>>) {
        val text = MessageJsonCodec.encode(threads)
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text, Charsets.UTF_8)
        if (!tmp.renameTo(file)) {
            file.writeText(text, Charsets.UTF_8)
            tmp.delete()
        }
    }
}
