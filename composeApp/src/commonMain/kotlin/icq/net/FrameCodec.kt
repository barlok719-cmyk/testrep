package icq.net

object FrameCodec {
    fun encode(payload: ByteArray): ByteArray {
        require(payload.size <= 16 * 1024 * 1024) { "frame too large" }
        val out = ByteArray(4 + payload.size)
        val n = payload.size
        out[0] = ((n ushr 24) and 0xff).toByte()
        out[1] = ((n ushr 16) and 0xff).toByte()
        out[2] = ((n ushr 8) and 0xff).toByte()
        out[3] = (n and 0xff).toByte()
        payload.copyInto(out, 4)
        return out
    }

    fun tryDecode(buffer: ByteArray): Pair<ByteArray, ByteArray>? {
        if (buffer.size < 4) return null
        val n = ((buffer[0].toInt() and 0xff) shl 24) or
            ((buffer[1].toInt() and 0xff) shl 16) or
            ((buffer[2].toInt() and 0xff) shl 8) or
            (buffer[3].toInt() and 0xff)
        if (n < 0 || n > 16 * 1024 * 1024) return null
        if (buffer.size < 4 + n) return null
        val payload = buffer.copyOfRange(4, 4 + n)
        val rest = buffer.copyOfRange(4 + n, buffer.size)
        return payload to rest
    }
}
