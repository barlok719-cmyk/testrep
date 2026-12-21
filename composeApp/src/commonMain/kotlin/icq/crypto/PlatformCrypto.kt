package icq.crypto

expect object PlatformCrypto {
    fun deriveKey(password: String, salt: ByteArray): ByteArray
    fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray
    fun decrypt(key: ByteArray, blob: ByteArray): ByteArray
}

object CryptoSession {
    private var key: ByteArray? = null

    val isReady: Boolean get() = key != null

    fun open(uin: String, password: String) {
        val salt = (uin.ifBlank { "guest" } + "|zombiq-v1").encodeToByteArray()
        key = PlatformCrypto.deriveKey(password.ifBlank { "anon" }, salt)
    }

    fun close() {
        key = null
    }

    fun seal(plaintext: String): ByteArray {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.encrypt(k, plaintext.encodeToByteArray())
    }

    fun open(blob: ByteArray): String {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.decrypt(k, blob).decodeToString()
    }
}
