package com.technonext.assignment.crypto

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties

/**
 * Manages a Keystore-backed master key and a wrapped data key.
 * The non-exportable master key encrypts (wraps) a 256-bit data key which is used for AES-GCM in native/Kotlin code.
 */
object KeystoreManager {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val MASTER_KEY_ALIAS = "AssignmentMasterKey"
    private const val PREFS_NAME = "crypto_prefs"
    private const val KEY_WRAPPED_DATA_KEY = "wrapped_data_key"
    private const val GCM_IV_LENGTH_BYTES = 12
    private const val DATA_KEY_LENGTH_BYTES = 32 // 256-bit data key

    // In-memory master key used only for unit tests when Android Keystore is unavailable
    @Volatile
    private var testMasterKey: SecretKey? = null

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Ensures master key exists in Android Keystore and returns it.
     * Falls back to an in-memory master key in unit test environments (Robolectric/JVM),
     * so JVM tests can run without the real Android Keystore provider.
     */
    private fun getOrCreateMasterKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getEntry(MASTER_KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existing != null) {
                existing.secretKey
            } else {
                val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                val spec = KeyGenParameterSpec.Builder(
                    MASTER_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
                keyGenerator.init(spec)
                keyGenerator.generateKey()
            }
        } catch (t: Throwable) {
            if (isUnitTestEnvironment()) {
                // Generate or reuse a process-local AES key for unit tests
                var local = testMasterKey
                if (local == null) {
                    val bytes = ByteArray(DATA_KEY_LENGTH_BYTES)
                    SecureRandom().nextBytes(bytes)
                    local = SecretKeySpec(bytes, "AES")
                    testMasterKey = local
                }
                local
            } else {
                throw t
            }
        }
    }

    /**
     * Returns the raw 256-bit data key by unwrapping the stored blob with the Keystore master key.
     * If not present, generates a new random key, wraps and stores it.
     */
    fun unwrapDataKey(context: Context): ByteArray {
        val prefs = getPrefs(context)
        val wrappedB64 = prefs.getString(KEY_WRAPPED_DATA_KEY, null)
        val master = getOrCreateMasterKey()
        return if (wrappedB64 == null) {
            val dataKey = ByteArray(DATA_KEY_LENGTH_BYTES)
            SecureRandom().nextBytes(dataKey)
            val wrapped = wrapWithKeystoreGcm(master, dataKey)
            prefs.edit().putString(KEY_WRAPPED_DATA_KEY, Base64.encodeToString(wrapped, Base64.NO_WRAP)).apply()
            dataKey
        } else {
            val wrapped = Base64.decode(wrappedB64, Base64.NO_WRAP)
            unwrapWithKeystoreGcm(master, wrapped)
        }
    }

    /**
     * Overwrites the given byte array contents with zeros.
     */
    fun wipe(bytes: ByteArray) {
        for (i in bytes.indices) bytes[i] = 0
    }

    private fun wrapWithKeystoreGcm(master: SecretKey, data: ByteArray): ByteArray {
        // Let Android Keystore or standard JCE generate a fresh random IV for encryption
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, master)
        val iv = cipher.iv
        val ct = cipher.doFinal(data)
        // store iv || ct (ct contains tag at tail)
        val out = ByteArray(iv.size + ct.size)
        System.arraycopy(iv, 0, out, 0, iv.size)
        System.arraycopy(ct, 0, out, iv.size, ct.size)
        return out
    }

    private fun unwrapWithKeystoreGcm(master: SecretKey, wrapped: ByteArray): ByteArray {
        require(wrapped.size > GCM_IV_LENGTH_BYTES) { "Invalid wrapped blob" }
        val iv = wrapped.copyOfRange(0, GCM_IV_LENGTH_BYTES)
        val ct = wrapped.copyOfRange(GCM_IV_LENGTH_BYTES, wrapped.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, master, GCMParameterSpec(128, iv))
        return cipher.doFinal(ct)
    }

    private fun isUnitTestEnvironment(): Boolean {
        return try {
            val fp = android.os.Build.FINGERPRINT ?: ""
            fp.contains("robolectric", ignoreCase = true)
        } catch (_: Throwable) {
            // If android.os.Build is missing or throws, assume JVM unit test
            true
        }
    }
}



