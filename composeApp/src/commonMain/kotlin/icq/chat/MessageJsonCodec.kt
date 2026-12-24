package icq.chat

/** Minimal JSON for chat threads: {"threads":{"id":[{"id":1,"in":true,"text":"..."}]}} */
object MessageJsonCodec {

    fun encode(threads: Map<String, List<ChatMessage>>): String {
        val body = threads.entries.joinToString(",") { (cid, msgs) ->
            val arr = msgs.joinToString(",") { m ->
                val text = escape(m.text)
                val cid = escape(m.clientMsgId)
                val sid = escape(m.serverMsgId)
                val st = m.status.name
                """{"id":${m.id},"in":${m.incoming},"text":"$text","cmid":"$cid","smid":"$sid","st":"$st"}"""
            }
            """"${escape(cid)}":[$arr]"""
        }
        return """{"threads":{$body}}"""
    }

    fun decode(raw: String): Map<String, List<ChatMessage>> {
        val t = raw.trim()
        if (t.isEmpty()) return emptyMap()
        val threadsIdx = t.indexOf("\"threads\"")
        if (threadsIdx < 0) return emptyMap()
        val mapStart = t.indexOf('{', threadsIdx + 9)
        if (mapStart < 0) return emptyMap()
        val mapEnd = findMatchingBrace(t, mapStart) ?: return emptyMap()
        val mapBody = t.substring(mapStart + 1, mapEnd)
        val out = mutableMapOf<String, List<ChatMessage>>()
        var i = 0
        while (i < mapBody.length) {
            val keyStart = mapBody.indexOf('"', i)
            if (keyStart < 0) break
            val keyEnd = mapBody.indexOf('"', keyStart + 1)
            if (keyEnd < 0) break
            val cid = unescape(mapBody.substring(keyStart + 1, keyEnd))
            val arrStart = mapBody.indexOf('[', keyEnd)
            if (arrStart < 0) break
            val arrEnd = findMatchingBracket(mapBody, arrStart) ?: break
            val arrBody = mapBody.substring(arrStart + 1, arrEnd)
            out[cid] = parseMessages(arrBody, cid)
            i = arrEnd + 1
        }
        return out
    }

    private fun parseMessages(arrBody: String, contactId: String): List<ChatMessage> {
        val list = mutableListOf<ChatMessage>()
        var i = 0
        while (i < arrBody.length) {
            val oStart = arrBody.indexOf('{', i)
            if (oStart < 0) break
            val oEnd = findMatchingBrace(arrBody, oStart) ?: break
            val obj = arrBody.substring(oStart, oEnd + 1)
            val id = longField(obj, "id") ?: 0L
            val incoming = boolField(obj, "in") ?: false
            val text = stringField(obj, "text") ?: ""
            val cmid = stringField(obj, "cmid") ?: ""
            val smid = stringField(obj, "smid") ?: ""
            val stName = stringField(obj, "st")
            val status = stName?.let { runCatching { MessageStatus.valueOf(it) }.getOrNull() }
                ?: if (incoming) MessageStatus.Delivered else MessageStatus.Sent
            list += ChatMessage(
                id = id,
                incoming = incoming,
                text = text,
                contactId = contactId,
                clientMsgId = cmid,
                serverMsgId = smid,
                status = status,
            )
            i = oEnd + 1
        }
        return list
    }

    private fun longField(obj: String, key: String): Long? {
        val re = Regex("\"$key\"\\s*:\\s*(-?\\d+)")
        return re.find(obj)?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun boolField(obj: String, key: String): Boolean? {
        val re = Regex("\"$key\"\\s*:\\s*(true|false)")
        val v = re.find(obj)?.groupValues?.get(1) ?: return null
        return v == "true"
    }

    private fun stringField(obj: String, key: String): String? {
        val re = Regex("\"$key\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
        val raw = re.find(obj)?.groupValues?.get(1) ?: return null
        return unescape(raw)
    }

    private fun escape(s: String): String = buildString {
        for (c in s) {
            when (c) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
    }

    private fun unescape(s: String): String = buildString {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    '\\' -> append('\\')
                    '"' -> append('"')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    else -> append(s[i + 1])
                }
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }

    private fun findMatchingBrace(s: String, openIdx: Int): Int? {
        var depth = 0
        var i = openIdx
        while (i < s.length) {
            when (s[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return i
                }
                '"' -> {
                    i++
                    while (i < s.length && s[i] != '"') {
                        if (s[i] == '\\') i++
                        i++
                    }
                }
            }
            i++
        }
        return null
    }

    private fun findMatchingBracket(s: String, openIdx: Int): Int? {
        var depth = 0
        var i = openIdx
        while (i < s.length) {
            when (s[i]) {
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) return i
                }
                '"' -> {
                    i++
                    while (i < s.length && s[i] != '"') {
                        if (s[i] == '\\') i++
                        i++
                    }
                }
            }
            i++
        }
        return null
    }
}
