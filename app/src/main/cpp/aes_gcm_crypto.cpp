#include "aes_gcm_crypto.h"
#include <vector>

#ifdef USE_SODIUM
#include <sodium.h>
#endif

bool crypto_generate_gcm_iv(std::vector<unsigned char>& iv_out) {
#ifdef USE_SODIUM
    iv_out.resize(12);
    randombytes_buf(iv_out.data(), iv_out.size());
    return true;
#else
    return false;
#endif
}

bool crypto_encrypt_gcm(
    const unsigned char* plain, std::size_t plain_len,
    const unsigned char* key32, std::size_t key_len,
    const unsigned char* iv12, std::size_t iv_len,
    const unsigned char* aad, std::size_t aad_len,
    std::vector<unsigned char>& ct_out) {
#ifdef USE_SODIUM
    if (key_len != 32 || iv_len != 12) return false;
    if (crypto_aead_aes256gcm_is_available() != 1) return false;
    ct_out.resize(plain_len + crypto_aead_aes256gcm_ABYTES);
    unsigned long long ct_len = 0;
    if (crypto_aead_aes256gcm_encrypt(
            ct_out.data(), &ct_len,
            plain, (unsigned long long)plain_len,
            aad, (unsigned long long)aad_len,
            nullptr, iv12, key32) != 0) {
        return false;
    }
    ct_out.resize((std::size_t)ct_len);
    return true;
#else
    return false;
#endif
}

bool crypto_decrypt_gcm(
    const unsigned char* payload, std::size_t payload_len,
    const unsigned char* key32, std::size_t key_len,
    const unsigned char* aad, std::size_t aad_len,
    std::vector<unsigned char>& plain_out) {
#ifdef USE_SODIUM
    if (key_len != 32 || payload_len < 12 + crypto_aead_aes256gcm_ABYTES) return false;
    if (crypto_aead_aes256gcm_is_available() != 1) return false;
    const unsigned char* iv = payload;
    const unsigned char* ct = payload + 12;
    std::size_t ct_len = payload_len - 12;
    if (ct_len < crypto_aead_aes256gcm_ABYTES) return false;
    plain_out.resize(ct_len - crypto_aead_aes256gcm_ABYTES);
    unsigned long long out_len = 0;
    if (crypto_aead_aes256gcm_decrypt(
            plain_out.data(), &out_len,
            nullptr,
            ct, (unsigned long long)ct_len,
            aad, (unsigned long long)aad_len,
            iv, key32) != 0) {
        return false;
    }
    plain_out.resize((std::size_t)out_len);
    return true;
#else
    return false;
#endif
}


