#pragma once
#include <vector>
#include <cstddef>

// Returns true on success, false otherwise
bool crypto_generate_gcm_iv(std::vector<unsigned char>& iv_out);

// AES-GCM encrypt
// plain, key (32B), iv(12B), optional aad
// On success, writes ciphertext||tag into ct_out and returns true
bool crypto_encrypt_gcm(
    const unsigned char* plain, std::size_t plain_len,
    const unsigned char* key32, std::size_t key_len,
    const unsigned char* iv12, std::size_t iv_len,
    const unsigned char* aad, std::size_t aad_len,
    std::vector<unsigned char>& ct_out);

// AES-GCM decrypt
// payload is iv||ciphertext||tag where iv is 12 bytes
// On success, writes plaintext into plain_out and returns true
bool crypto_decrypt_gcm(
    const unsigned char* payload, std::size_t payload_len,
    const unsigned char* key32, std::size_t key_len,
    const unsigned char* aad, std::size_t aad_len,
    std::vector<unsigned char>& plain_out);


