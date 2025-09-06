package com.technonext.assignment.crypto

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom

/**
 * Kotlin AES-GCM fallback if native/libsodium is unavailable.
 */
object AesGcmFallback {
    private const val IV_LEN = 12

    fun generateIv(): ByteArray = ByteArray(IV_LEN).also { SecureRandom().nextBytes(it) }

    fun encryptToPayloadBase64(plain: ByteArray, key32: ByteArray, aad: ByteArray? = null, iv12: ByteArray? = null): String {
        val iv = iv12 ?: generateIv()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val keySpec = SecretKeySpec(key32, "AES")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(128, iv))
        if (aad != null && aad.isNotEmpty()) cipher.updateAAD(aad)
        val ct = cipher.doFinal(plain)
        val payload = ByteArray(iv.size + ct.size)
        System.arraycopy(iv, 0, payload, 0, iv.size)
        System.arraycopy(ct, 0, payload, iv.size, ct.size)
        return Base64.encodeToString(payload, Base64.NO_WRAP)
    }
}



