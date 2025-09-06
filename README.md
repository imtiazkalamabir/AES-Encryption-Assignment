# NDK Encryption API Demo

This Android project demonstrates the implementation of API calls with encrypted key authorization using the Android NDK (Native Development Kit). The project showcases how to integrate C/C++ encryption mechanisms with Kotlin Android applications through JNI (Java Native Interface).

## Features

- **AES Encryption**: Implements AES-128 encryption in C++ using the Android NDK
- **JNI Integration**: Seamless communication between Kotlin and native C++ code
- **Retrofit API Integration**: Modern HTTP client with encrypted authentication headers
- **Comprehensive Testing**: Unit tests for both encryption and API functionality
- **User-Friendly UI**: Simple interface to test all functionality

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── cpp/                    # Native C++ code
│   │   │   ├── CMakeLists.txt      # CMake build configuration
│   │   │   ├── aes.h              # AES encryption header
│   │   │   ├── aes.cpp            # AES encryption implementation
│   │   │   └── encryption.cpp     # JNI interface
│   │   ├── java/com/technonext/assignment/
│   │   │   ├── EncryptionHelper.kt    # JNI wrapper class
│   │   │   ├── MainActivity.kt        # Main activity with UI
│   │   │   ├── api/
│   │   │   │   └── ApiService.kt      # Retrofit API interface
│   │   │   ├── model/
│   │   │   │   └── ApiResponse.kt     # Data models
│   │   │   ├── network/
│   │   │   │   └── NetworkConfig.kt   # Network configuration
│   │   │   └── service/
│   │   │       └── AuthService.kt     # Authentication service
│   │   └── res/
│   │       └── layout/
│   │           └── activity_main.xml  # UI layout
│   └── test/
│       └── java/com/technonext/assignment/
│           ├── EncryptionHelperTest.kt # Unit tests for encryption
│           └── AuthServiceTest.kt      # Unit tests for auth service
```

## Technical Implementation

### 1. NDK Configuration

The project is configured to use the Android NDK with CMake:

```kotlin
// app/build.gradle.kts
android {
    defaultConfig {
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
        
        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++17"
                arguments += "-DANDROID_STL=c++_shared"
            }
        }
    }
    
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}
```

### 2. AES Encryption Implementation

The AES encryption is implemented in C++ with the following features:

- **AES-128 encryption** with proper key expansion
- **PKCS7 padding** for variable-length inputs
- **S-box substitution** and **MixColumns** operations
- **Round key generation** with proper constants

Key functions:
- `AESEncrypt()`: Main encryption function
- `KeyExpansion()`: Generates round keys from master key
- `SubBytes()`, `ShiftRows()`, `MixColumns()`: AES transformation functions

### 3. JNI Interface

The JNI interface provides two main functions:

```cpp
// Generate encrypted authentication key
JNIEXPORT jstring JNICALL
Java_com_technonext_assignment_EncryptionHelper_generateAuthKey(JNIEnv *env, jobject thiz, jstring input);

// Generate hash for additional security
JNIEXPORT jstring JNICALL
Java_com_technonext_assignment_EncryptionHelper_generateHash(JNIEnv *env, jobject thiz, jstring input);
```

### 4. Kotlin Integration

The `EncryptionHelper` class provides a clean Kotlin interface:

```kotlin
class EncryptionHelper {
    companion object {
        init {
            System.loadLibrary("encryption")
        }
    }
    
    external fun generateAuthKey(input: String): String
    external fun generateHash(input: String): String
    
    fun generateCompleteAuthKey(userId: String, sessionId: String): String {
        val timestamp = System.currentTimeMillis()
        val combinedInput = "${userId}_${sessionId}_${timestamp}"
        
        val encryptedKey = generateAuthKey(combinedInput)
        val hash = generateHash(combinedInput)
        
        return "${encryptedKey}_${hash}"
    }
}
```

### 5. API Integration

The project uses Retrofit for API calls with encrypted authentication:

```kotlin
interface ApiService {
    @GET("test")
    suspend fun testAuthKey(
        @Header("AuthKey") authKey: String,
        @Query("timestamp") timestamp: Long = System.currentTimeMillis()
    ): Response<ApiResponse<TestResponse>>
}
```

## Usage

### Running the Application

1. **Build the project**:
   ```bash
   ./gradlew assembleDebug
   ```

2. **Install on device/emulator**:
   ```bash
   ./gradlew installDebug
   ```

3. **Run the app** and use the UI to test:
   - Enter User ID and Session ID
   - Click "Test NDK Encryption" to verify encryption works
   - Click "Test API Call with Encrypted Auth" to test API integration
   - Click "Health Check" to verify network connectivity

### Testing

Run the unit tests:

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.technonext.assignment.EncryptionHelperTest"
./gradlew test --tests "com.technonext.assignment.AuthServiceTest"
```

## Security Considerations

### Current Implementation
- Uses a fixed AES key for demonstration purposes
- Implements basic PKCS7 padding
- Includes timestamp-based uniqueness

### Production Recommendations
- **Key Management**: Use Android Keystore for secure key storage
- **Key Derivation**: Implement PBKDF2 or similar for key derivation
- **Randomization**: Use cryptographically secure random number generation
- **Key Rotation**: Implement regular key rotation mechanisms
- **Certificate Pinning**: Add certificate pinning for API calls
- **Obfuscation**: Use ProGuard/R8 for code obfuscation

## Dependencies

The project uses the following key dependencies:

```kotlin
// Network
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Lifecycle
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
```

## API Endpoints

The demo uses `jsonplaceholder.typicode.com` for testing. In a real implementation, you would:

1. **Replace the base URL** in `NetworkConfig.kt`
2. **Implement proper server-side validation** of the AuthKey header
3. **Add proper error handling** for authentication failures
4. **Implement token refresh** mechanisms

## Troubleshooting

### Common Issues

1. **NDK Build Failures**:
   - Ensure NDK is installed in Android Studio
   - Check CMake version compatibility
   - Verify ABI filters match your target devices

2. **JNI Loading Errors**:
   - Verify library name matches CMakeLists.txt
   - Check that native methods are properly declared
   - Ensure proper method signatures

3. **API Call Failures**:
   - Check internet permissions in AndroidManifest.xml
   - Verify network connectivity
   - Check API endpoint availability

### Debug Tips

- Use `adb logcat` to view native library logs
- Enable HTTP logging in `NetworkConfig.kt`
- Use breakpoints in JNI methods for debugging
- Check device logs for NDK-related errors

## Future Enhancements

1. **Enhanced Security**:
   - Implement RSA encryption for key exchange
   - Add digital signatures for message integrity
   - Use hardware-backed keystore

2. **Performance Optimization**:
   - Implement encryption caching
   - Add background processing for large data
   - Optimize native code performance

3. **Additional Features**:
   - Biometric authentication integration
   - Multi-factor authentication
   - Session management
   - Offline encryption capabilities

## License

This project is for educational and demonstration purposes. Please ensure compliance with your organization's security policies before using in production.

## Contributing

Feel free to submit issues and enhancement requests. When contributing:

1. Follow the existing code style
2. Add appropriate unit tests
3. Update documentation as needed
4. Ensure all tests pass before submitting

---

**Note**: This implementation is for educational purposes. For production use, consult with security experts and implement additional security measures as required by your specific use case.

