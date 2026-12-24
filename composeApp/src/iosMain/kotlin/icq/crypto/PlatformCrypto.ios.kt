package icq.crypto

/**
 * TEMPORARY iOS stand-in. XOR is NOT encryption.
 * Do not use for real messaging. Replace with CryptoKit AES-GCM.
 * Marked provisional under architecture cleanup 0.2.0.
 */
actual object PlatformCrypto {
    actual fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val mixed = password.encodeToByteArray() + salt
        val out = ByteArray(32)
        for (i in mixed.indices) {
            out[i % 32] = (out[i % 32].toInt() xor mixed[i].toInt() xor (i * 31)).toByte()
        }
        return out
    }

    actual fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray {
        val out = ByteArray(plaintext.size)
        for (i in plaintext.indices) {
            out[i] = (plaintext[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return out
    }

    actual fun decrypt(key: ByteArray, blob: ByteArray): ByteArray = encrypt(key, blob)
}
