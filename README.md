# Android Assignment - MVVM Clean Architecture with NDK Encryption

An Android application demonstrating **MVVM Clean Architecture** with **NDK-based AES-GCM encryption** and **API integration**. The app showcases secure authentication using native C++ encryption libraries and follows modern Android development best practices.

## 🏗️ **Architecture Overview**

This project implements **Clean Architecture** with **MVVM pattern** using manual dependency injection:

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│  ┌─────────────────┐    ┌──────────────────────────────────┐ │
│  │   MainActivity  │────│         MainViewModel           │ │
│  │   (UI/View)     │    │      (Business Logic)           │ │
│  └─────────────────┘    └──────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────┐
│                     Domain Layer                            │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                   Use Cases                             │ │
│  │  • TestEncryptedAuthUseCase                             │ │
│  │  • PerformHealthCheckUseCase                            │ │
│  │  • GenerateEncryptedKeyUseCase                          │ │
│  │  • AuthenticateUserUseCase                              │ │
│  │  • GetUserProfileUseCase                                │ │
│  └─────────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │              Repository Interface                       │ │
│  │                AuthRepository                           │ │
│  └─────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────┐
│                     Data Layer                              │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │            Repository Implementation                     │ │
│  │               AuthRepositoryImpl                        │ │
│  └─────────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                Data Sources                             │ │
│  │  • ApiService (REST API)                               │ │
│  │  • TestApiService (Testing API)                        │ │
│  │  • EncryptionHelper (NDK Crypto)                       │ │
│  └─────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## 🔐 **Security Features**

### **NDK-based AES-GCM Encryption**
- **Native C++ Implementation**: Uses libsodium for cryptographic operations
- **AES-GCM Algorithm**: Provides both confidentiality and authenticity
- **Android Keystore Integration**: Secure key storage and management
- **Fallback Mechanism**: Kotlin-based AES-GCM if native library fails

### **Encryption Flow**
1. **Key Generation**: Secure keys stored in Android Keystore
2. **Data Encryption**: User credentials encrypted with AES-GCM
3. **AuthKey Creation**: Base64-encoded payload (IV || Ciphertext || Tag)
4. **API Authentication**: Encrypted AuthKey sent as HTTP header

## 🚀 **Key Features**

- ✅ **MVVM Clean Architecture** with manual dependency injection
- ✅ **NDK Integration** with C++ encryption libraries
- ✅ **AES-GCM Encryption** for secure authentication
- ✅ **Android Keystore** integration for key management
- ✅ **Reactive UI** using StateFlow and Coroutines
- ✅ **API Integration** with Retrofit and OkHttp
- ✅ **Error Handling** with Result types
- ✅ **Modern Android** development practices

## 📱 **App Functionality**

### **Main Features**
1. **NDK Encryption Test**: Test native AES-GCM encryption
2. **API Authentication**: Test encrypted authentication with remote API
3. **Health Check**: Monitor API availability
4. **User Authentication**: Complete user auth flow
5. **User Profile**: Fetch user profile data

### **UI Components**
- User ID and Session ID input fields
- Three action buttons for different operations
- Real-time result display with scrollable output
- Progress indicators for async operations
- Toast notifications for user feedback

## 🛠️ **Technical Stack**

### **Languages & Frameworks**
- **Kotlin**: Main application language
- **C++**: NDK encryption implementation
- **XML**: UI layouts

### **Architecture Components**
- **ViewModel**: UI-related data holder
- **StateFlow**: Reactive state management
- **Coroutines**: Asynchronous programming
- **ViewBinding**: Type-safe view access

### **Networking**
- **Retrofit**: REST API client
- **OkHttp**: HTTP client
- **Gson**: JSON serialization

### **Security**
- **NDK**: Native development kit
- **libsodium**: Cryptographic library
- **Android Keystore**: Secure key storage
- **AES-GCM**: Authenticated encryption

## 📁 **Project Structure**

```
app/src/main/
├── java/com/technonext/assignment/
│   ├── presentation/               # Presentation Layer
│   │   ├── MainViewModel.kt       # ViewModel with UI state
│   │   └── ViewModelFactory.kt    # ViewModel factory
│   ├── domain/                    # Domain Layer
│   │   ├── repository/
│   │   │   └── AuthRepository.kt  # Repository interface
│   │   └── usecase/               # Business logic use cases
│   │       ├── TestEncryptedAuthUseCase.kt
│   │       ├── PerformHealthCheckUseCase.kt
│   │       ├── GenerateEncryptedKeyUseCase.kt
│   │       ├── AuthenticateUserUseCase.kt
│   │       └── GetUserProfileUseCase.kt
│   ├── data/                      # Data Layer
│   │   └── repository/
│   │       └── AuthRepositoryImpl.kt # Repository implementation
│   ├── di/                        # Dependency Injection
│   │   └── AppContainer.kt        # Manual DI container
│   ├── api/                       # API interfaces
│   │   ├── ApiService.kt
│   │   └── TestApiService.kt
│   ├── model/                     # Data models
│   │   ├── ApiResponse.kt
│   │   ├── AuthResponse.kt
│   │   └── User.kt
│   ├── network/                   # Network configuration
│   │   └── NetworkConfig.kt
│   ├── crypto/                    # Cryptographic utilities
│   │   ├── KeystoreManager.kt
│   │   └── AesGcmFallback.kt
│   ├── service/                   # Service layer
│   │   └── AuthService.kt
│   ├── EncryptionHelper.kt        # Main encryption interface
│   ├── NativeCrypto.kt           # JNI bridge
│   ├── MainActivity.kt            # Main activity
│   └── AssignmentApplication.kt   # Application class
├── cpp/                           # NDK Implementation
│   ├── CMakeLists.txt            # CMake build configuration
│   ├── aes_gcm_crypto.cpp        # AES-GCM implementation
│   ├── aes_gcm_crypto.h          # Crypto headers
│   └── JniCallNative.cpp         # JNI interface
└── res/                          # Android resources
    ├── layout/
    │   └── activity_main.xml     # Main UI layout
    ├── values/
    │   ├── strings.xml
    │   ├── colors.xml
    │   └── themes.xml
    └── ...
```

## 🔧 **Build Requirements**

### **Environment**
- **Android Studio**: Arctic Fox or later
- **Android SDK**: API 24+ (Android 7.0)
- **NDK**: Version 21.0 or later
- **CMake**: 3.22.1 or later

### **Dependencies**
```kotlin
// Core Android
implementation 'androidx.core:core-ktx:1.10.1'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.10.0'

// Architecture Components
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.7.0'

// Networking
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
```

## 🚀 **Getting Started**

### **1. Clone Repository**
```bash
git clone <repository-url>
cd Assignment
```

### **2. Open in Android Studio**
- Open Android Studio
- Select "Open an existing project"
- Navigate to the project directory

### **3. Build Project**
```bash
./gradlew clean assembleDebug
```

### **4. Run Application**
- Connect Android device or start emulator
- Click "Run" button in Android Studio
- Or use command line:
```bash
./gradlew installDebug
```

## 📖 **Usage Instructions**

### **Testing NDK Encryption**
1. Enter User ID and Session ID
2. Click "Test NDK Encryption"
3. View encrypted AuthKey in results

### **Testing API Authentication**
1. Enter User ID and Session ID
2. Click "Test API Call with Encrypted Auth"
3. View API response with authentication headers

### **Health Check**
1. Click "Health Check"
2. Monitor API availability status

## 🧪 **Testing**

### **Unit Tests**
```bash
./gradlew test
```

- Unit tests (local JVM with Robolectric + MockWebServer)
  - Run: `./gradlew test` (no emulator/instrumentation required)
  - Covers:
    - `EncryptionHelper.generateAuthKeyGcm`: verifies Base64 payload format (IV 12 bytes, tag 16 bytes)
    - `AuthRepositoryImpl.testEncryptedAuth`: verifies AuthKey header is sent and server response is parsed into `Result<Map<String, Any>>`

### **Instrumented Tests**
```bash
./gradlew connectedAndroidTest
```

### **Manual Testing**
- Test encryption with various input combinations
- Verify API responses and error handling
- Check UI state updates and loading indicators

## 🔍 **API Endpoints**

The app uses **httpbin.org** for testing purposes:

- **Authentication Test**: `GET /headers` with AuthKey header
- **Health Check**: `GET /status/200`
- **User Profile**: Mock endpoints for demonstration

## 🏆 **Best Practices Implemented**

- **Clean Architecture**: Separation of concerns across layers
- **SOLID Principles**: Single responsibility, dependency inversion
- **Reactive Programming**: StateFlow for reactive UI updates
- **Error Handling**: Result types for safe error propagation
- **Security**: Native encryption with secure key storage
- **Testing**: Structured for comprehensive unit testing
- **Performance**: Lazy initialization and efficient coroutines

