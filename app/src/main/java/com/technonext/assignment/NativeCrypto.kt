package com.technonext.assignment

/**
 * JNI bridge for native AES-GCM using libsodium (if available).
 */
object NativeCrypto {
    init {
        try {
            System.loadLibrary("encryption")
        } catch (_: Throwable) {
        }
    }

    external fun generateIvGcm(): ByteArray?

    /**
     * @return ciphertext||tag or null if native path unavailable
     */
    external fun encryptAesGcm(plain: ByteArray, key: ByteArray, iv: ByteArray, aad: ByteArray? = null): ByteArray?

    /**
     * Expects payload formatted as iv||ciphertext||tag; returns plaintext or null on auth failure
     */
    external fun decryptAesGcm(payload: ByteArray, key: ByteArray, aad: ByteArray? = null): ByteArray?
}



