# Architecture Restructuring - Clean Architecture Implementation

## New Directory Structure

```
app/src/main/java/com/thrillathon/tenant/
├── api/                          # API Service Layer
│   ├── TenantAuthApiService.kt   # Login, register, OTP operations
│   ├── UserApiService.kt          # User/guest operations
│   └── TenantApiService.kt        # Tenant profile operations
│
├── repository/                    # Repository Layer
│   ├── TenantAuthRepository.kt   # Auth use cases
│   ├── TenantRepository.kt       # Tenant profile use cases
│   ├── UserRepository.kt         # User/guest use cases
│   └── UserApiRepository.kt      # Legacy - to be deprecated
│
├── ui/                            # UI Layer - Feature Based
│   ├── login/                     # Login Feature
│   │   ├── LoginActivity.kt
│   │   └── LoginViewModel.kt      # (to be created)
│   │
│   ├── main/                      # Main App Feature
│   │   ├── MainActivity.kt
│   │   └── MainViewModel.kt       # (to be created)
│   │
│   ├── dashboard/                 # Dashboard Feature
│   │   ├── DashboardFragment.kt
│   │   ├── DashboardViewModel.kt
│   │   └── FaceOverlayView.kt
│   │
│   ├── organiser/                 # Organiser/Profile Feature
│   │   ├── OrganiserFragment.kt
│   │   ├── OrganiserViewModel.kt
│   │   ├── FaceCheckInActivity.kt
│   │   └── AddNewGuestActivity.kt
│   │
│   ├── users/                     # Users/Guests Feature
│   │   ├── UserFragment.kt
│   │   ├── UserViewModel.kt       # (to be created)
│   │   └── UserAdapter.kt         # (to be moved from Adapter/)
│   │
│   └── settings/                  # Settings Feature
│       ├── SettingsFragment.kt
│       └── SettingsViewModel.kt
│
├── model/                         # Data Models
├── utils/                         # Utilities
├── Adapter/                       # Adapters (to be organized)
└── data/                          # Data classes
```

## Architecture Pattern: Clean Architecture with Layers

### 1. API Service Layer (`api/`)
**Responsibility**: Handle raw API communication
- Low-level HTTP operations
- Request/response handling
- Error logging
- No business logic

**Services**:
- `TenantAuthApiService` - Auth endpoints
- `UserApiService` - User endpoints
- `TenantApiService` - Tenant profile endpoints

### 2. Repository Layer (`repository/`)
**Responsibility**: Manage data from multiple sources
- Wrap API services with Result types
- Business logic implementation
- Data parsing and mapping
- Error handling and conversion

**Repositories**:
- `TenantAuthRepository` - Login/register/OTP workflows
- `TenantRepository` - Tenant profile management
- `UserRepository` - User/guest management

### 3. UI Layer (`ui/[feature]/`)
**Responsibility**: Feature-specific components
- Activities & Fragments
- ViewModels for state management
- UI adapters
- Feature-specific utilities

**Structure**: Feature-based (not layer-based)
- Each feature folder contains all components for that feature
- Example: `ui/login/` contains LoginActivity + LoginViewModel

## API Service Classes

### TenantAuthApiService
```kotlin
suspend fun login(email: String, password: String): JSONObject?
suspend fun requestOtp(phone: String, tenantId: String): JSONObject?
suspend fun verifyOtpAndRegister(phone: String, tenantId: String, code: String): JSONObject?
```

### UserApiService
```kotlin
suspend fun getTenantUsers(tenantId: String): JSONObject?
suspend fun addGuest(tenantId: String, guestData: JSONObject): JSONObject?
```

### TenantApiService
```kotlin
suspend fun getTenantProfile(tenantId: String): JSONObject?
suspend fun updateTenantProfile(tenantId: String, profileData: JSONObject): JSONObject?
```

## Repository Classes

### TenantAuthRepository
Uses `TenantAuthApiService`
```kotlin
suspend fun login(email: String, password: String): Result<JSONObject>
suspend fun requestOtp(phone: String, tenantId: String): Result<JSONObject>
suspend fun verifyOtpAndRegister(...): Result<JSONObject>
```

### UserRepository
Uses `UserApiService`
```kotlin
suspend fun getTenantUsers(tenantId: String): Result<List<User>>
suspend fun addGuest(tenantId: String, guestData: JSONObject): Result<JSONObject>
```

### TenantRepository
Uses `TenantApiService`
```kotlin
suspend fun getTenantProfile(tenantId: String): Result<JSONObject>
suspend fun updateTenantProfile(...): Result<JSONObject>
```

## Migration Guide

### Step 1: Update Dependencies in Activities/Fragments
Before:
```kotlin
val apiRepository = UserApiRepository(token)
```

After:
```kotlin
val userRepository = UserRepository(token)
val tenantAuthRepository = TenantAuthRepository()
```

### Step 2: Update API Calls Pattern
Before:
```kotlin
apiRepository.getTenantUsers(tenantId, onSuccess = { users ->
    // handle users
}, onError = { error ->
    // handle error
})
```

After:
```kotlin
viewModelScope.launch {
    val result = userRepository.getTenantUsers(tenantId)
    result.onSuccess { users ->
        // handle users
    }.onFailure { error ->
        // handle error
    }
}
```

## Benefits of This Structure

1. **Separation of Concerns**
   - API layer only handles HTTP
   - Repository layer handles business logic
   - UI layer handles presentation

2. **Testability**
   - Easy to mock API services
   - Easy to test repositories independently
   - ViewModels can be tested without UI

3. **Reusability**
   - Repositories can be used by multiple ViewModels
   - API services can be reused across different repositories

4. **Maintainability**
   - Clear folder structure by feature
   - Easy to find and modify code
   - Single Responsibility Principle

5. **Scalability**
   - Easy to add new features
   - Easy to add new API endpoints
   - Easy to add new repositories

## Implementation Status

✅ Completed:
- TenantAuthApiService
- UserApiService
- TenantApiService
- TenantAuthRepository
- UserRepository
- TenantRepository
- LoginActivity moved to ui/login with updated package

📝 In Progress:
- Moving other Activities/Fragments
- Updating package names throughout
- Creating ViewModels in feature folders
- Updating imports in Activities/Fragments

⏳ TODO:
- Move MainActivity to ui/main
- Move UserFragment to ui/users
- Move SettingsFragment to ui/settings
- Move OrganiserFragment to ui/organiser
- Update all import statements
- Move ViewModels to appropriate ui/feature folders
- Create new ViewModels if needed
- Update AndroidManifest.xml with new package paths
- Test end-to-end compilation
