package icq.net

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BytePipe {
    private val aToB = Channel<ByteArray>(Channel.UNLIMITED)
    private val bToA = Channel<ByteArray>(Channel.UNLIMITED)

    val client: ByteEndpoint = Endpoint(write = aToB, read = bToA)
    val server: ByteEndpoint = Endpoint(write = bToA, read = aToB)

    private class Endpoint(
        private val write: Channel<ByteArray>,
        private val read: Channel<ByteArray>,
    ) : ByteEndpoint {
        private val bufMutex = Mutex()
        private var buf = ByteArray(0)

        override suspend fun send(payload: ByteArray) {
            write.send(payload.copyOf())
        }

        override suspend fun receiveFrame(): ByteArray {
            while (true) {
                bufMutex.withLock {
                    val decoded = FrameCodec.tryDecode(buf)
                    if (decoded != null) {
                        buf = decoded.second
                        return decoded.first
                    }
                }
                val chunk = read.receive()
                bufMutex.withLock {
                    buf = buf + chunk
                }
            }
        }
    }
}

interface ByteEndpoint {
    suspend fun send(payload: ByteArray)
    suspend fun receiveFrame(): ByteArray
}

suspend fun ByteEndpoint.sendFrame(payload: ByteArray) {
    send(FrameCodec.encode(payload))
}
