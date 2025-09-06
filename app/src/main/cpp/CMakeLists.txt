cmake_minimum_required(VERSION 3.22.1)

project("encryption")

# Add the encryption library
add_library(
    encryption
    SHARED
    aes_gcm_crypto.cpp
    JniCallNative.cpp
)

# Include directories
target_include_directories(
    encryption
    PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# Link libraries
find_library(
    log-lib
    log
)

target_link_libraries(
    encryption
    ${log-lib}
)
