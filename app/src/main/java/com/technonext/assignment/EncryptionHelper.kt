package com.technonext.assignment

import android.content.Context
import android.util.Base64
import com.technonext.assignment.NativeCrypto
import com.technonext.assignment.crypto.AesGcmFallback
import com.technonext.assignment.crypto.KeystoreManager

/**
 * Encryption helper for AES-GCM AuthKey generation.
 */
class EncryptionHelper {

    companion object {
        private const val TAG = "EncryptionHelper"
        @Volatile private var nativeLoaded = false

        private fun logDebug(message: String) {
            try {
                android.util.Log.d(TAG, message)
            } catch (_: Throwable) {
                // JVM tests without Android Log
                println("$TAG: $message")
            }
        }

        private fun logWarn(message: String, t: Throwable?) {
            try {
                android.util.Log.w(TAG, message, t)
            } catch (_: Throwable) {
                System.err.println("$TAG WARN: $message ${t?.message}")
            }
        }

        init {
            try {
                System.loadLibrary("encryption")
                nativeLoaded = true
                logDebug("Native library loaded")
            } catch (t: Throwable) {
                nativeLoaded = false
                logWarn("Native library not loaded; will use Kotlin fallback when needed", t)
            }
        }
    }

    /**
     * Generate AES-GCM AuthKey: Base64(iv || ciphertext || tag)
     * Prefers native/libsodium; falls back to Kotlin AES-GCM if unavailable.
     */
    fun generateAuthKeyGcm(context: Context, input: String, aad: String? = null): String {
        val dataKey = KeystoreManager.unwrapDataKey(context)
        try {
            val message = "${input}_${System.currentTimeMillis()}".toByteArray(Charsets.UTF_8)
            val aadBytes = aad?.toByteArray(Charsets.UTF_8)

            if (nativeLoaded) {
                try {
                    val iv = NativeCrypto.generateIvGcm()
                    logDebug("GCM generate: msg=${message.size}, iv?=${iv?.size}, aad?=${aadBytes?.size}")
                    if (iv != null && iv.size == 12) {
                        val ct = NativeCrypto.encryptAesGcm(message, dataKey, iv, aadBytes)
                        if (ct != null && ct.isNotEmpty()) {
                            val payload = ByteArray(iv.size + ct.size)
                            System.arraycopy(iv, 0, payload, 0, iv.size)
                            System.arraycopy(ct, 0, payload, iv.size, ct.size)
                            val b64 = Base64.encodeToString(payload, Base64.NO_WRAP)
                            logDebug("GCM native payload=${payload.size}, b64Len=${b64.length}")
                            return b64
                        } else {
                            logDebug("GCM native returned null/empty, falling back")
                        }
                    } else {
                        logDebug("GCM iv unavailable, falling back")
                    }
                } catch (t: Throwable) {
                    logWarn("Native GCM path failed; falling back", t)
                }
            }

            val b64 = AesGcmFallback.encryptToPayloadBase64(message, dataKey, aadBytes)
            logDebug("GCM fallback b64Len=${b64.length}")
            return b64
        } finally {
            KeystoreManager.wipe(dataKey)
        }
    }
}
