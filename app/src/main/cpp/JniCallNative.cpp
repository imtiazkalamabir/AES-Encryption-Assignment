#include <jni.h>
#include <vector>
#include <string>
#include <cstring>
#include <android/log.h>
#include "aes_gcm_crypto.h"

#ifdef USE_SODIUM
#include <sodium.h>
#endif

#define LOG_TAG "NDK-GCM"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static jbyteArray toJByteArray(JNIEnv* env, const std::vector<unsigned char>& data) {
    jbyteArray arr = env->NewByteArray(static_cast<jsize>(data.size()));
    if (!arr) return nullptr;
    if (!data.empty()) {
        env->SetByteArrayRegion(arr, 0, static_cast<jsize>(data.size()), reinterpret_cast<const jbyte*>(data.data()));
    }
    return arr;
}

extern "C" {

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
#ifdef USE_SODIUM
    if (sodium_init() < 0) {
        LOGE("sodium_init failed");
        return JNI_ERR;
    }
    LOGD("sodium_init OK");
#else
    LOGD("USE_SODIUM not defined - native AES-GCM disabled (fallback in Kotlin)");
#endif
    return JNI_VERSION_1_6;
}

JNIEXPORT jbyteArray JNICALL
Java_com_technonext_assignment_NativeCrypto_generateIvGcm(JNIEnv* env, jobject /*thiz*/) {
    std::vector<unsigned char> iv;
    if (crypto_generate_gcm_iv(iv)) {
        LOGD("generateIvGcm: generated %zu bytes", iv.size());
        return toJByteArray(env, iv);
    }
    LOGD("generateIvGcm: unavailable, returning null (fallback)");
    return nullptr;
}

JNIEXPORT jbyteArray JNICALL
Java_com_technonext_assignment_NativeCrypto_encryptAesGcm(JNIEnv* env, jobject /*thiz*/, jbyteArray jPlain, jbyteArray jKey, jbyteArray jIv, jbyteArray jAad) {
    jsize plain_len = env->GetArrayLength(jPlain);
    jsize key_len = env->GetArrayLength(jKey);
    jsize iv_len = env->GetArrayLength(jIv);
    LOGD("encryptAesGcm: plain=%d, key=%d, iv=%d", plain_len, key_len, iv_len);
    if (key_len != 32 || iv_len != 12 || plain_len <= 0) {
        LOGE("encryptAesGcm: invalid args");
        return nullptr;
    }
    std::vector<unsigned char> plain(static_cast<size_t>(plain_len));
    std::vector<unsigned char> key(32);
    std::vector<unsigned char> iv(12);
    env->GetByteArrayRegion(jPlain, 0, plain_len, reinterpret_cast<jbyte*>(plain.data()));
    env->GetByteArrayRegion(jKey, 0, key_len, reinterpret_cast<jbyte*>(key.data()));
    env->GetByteArrayRegion(jIv, 0, iv_len, reinterpret_cast<jbyte*>(iv.data()));

    std::vector<unsigned char> aad;
    if (jAad != nullptr) {
        jsize len = env->GetArrayLength(jAad);
        if (len > 0) {
            aad.resize(static_cast<size_t>(len));
            env->GetByteArrayRegion(jAad, 0, len, reinterpret_cast<jbyte*>(aad.data()));
        }
    }

    std::vector<unsigned char> ct;
    bool ok = crypto_encrypt_gcm(
        plain.data(), plain.size(),
        key.data(), key.size(),
        iv.data(), iv.size(),
        aad.empty() ? nullptr : aad.data(), aad.size(),
        ct);
    std::fill(key.begin(), key.end(), 0);
    if (!ok) {
        LOGE("encryptAesGcm: encryption failed");
        return nullptr;
    }
    LOGD("encryptAesGcm: output len=%zu", ct.size());
    return toJByteArray(env, ct);
}

JNIEXPORT jbyteArray JNICALL
Java_com_technonext_assignment_NativeCrypto_decryptAesGcm(JNIEnv* env, jobject /*thiz*/, jbyteArray jPayload, jbyteArray jKey, jbyteArray jAad) {
    jsize payload_len = env->GetArrayLength(jPayload);
    jsize key_len = env->GetArrayLength(jKey);
    LOGD("decryptAesGcm: payload=%d, key=%d", payload_len, key_len);
    if (key_len != 32 || payload_len <= 12) {
        LOGE("decryptAesGcm: invalid args");
        return nullptr;
    }
    std::vector<unsigned char> payload(static_cast<size_t>(payload_len));
    env->GetByteArrayRegion(jPayload, 0, payload_len, reinterpret_cast<jbyte*>(payload.data()));

    std::vector<unsigned char> key(32);
    env->GetByteArrayRegion(jKey, 0, key_len, reinterpret_cast<jbyte*>(key.data()));

    std::vector<unsigned char> aad;
    if (jAad != nullptr) {
        jsize len = env->GetArrayLength(jAad);
        if (len > 0) {
            aad.resize(static_cast<size_t>(len));
            env->GetByteArrayRegion(jAad, 0, len, reinterpret_cast<jbyte*>(aad.data()));
        }
    }

    std::vector<unsigned char> plain;
    bool ok = crypto_decrypt_gcm(
        payload.data(), payload.size(),
        key.data(), key.size(),
        aad.empty() ? nullptr : aad.data(), aad.size(),
        plain);
    std::fill(key.begin(), key.end(), 0);
    if (!ok) {
        LOGE("decryptAesGcm: auth failed");
        return nullptr;
    }
    LOGD("decryptAesGcm: output len=%zu", plain.size());
    return toJByteArray(env, plain);
}

}



