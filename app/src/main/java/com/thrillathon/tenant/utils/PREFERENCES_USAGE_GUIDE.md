/**
 * PreferencesManager Usage Guide
 * 
 * A centralized utility for managing SharedPreferences in the Whoopie application.
 * Store and retrieve authentication tokens, organizer information, and session data.
 */

// INITIALIZATION
// ==============
// In any Activity or Fragment:
val preferencesManager = PreferencesManager(context)


// STORING A LOGIN TOKEN
// =====================
val token = "your_auth_token_from_api"
preferencesManager.saveAuthToken(token)


// RETRIEVING THE LOGIN TOKEN
// ===========================
val storedToken = preferencesManager.getAuthToken()
if (storedToken != null) {
    // Token exists, use it for API calls
    val request = Request.Builder()
        .url("api_endpoint")
        .addHeader("Authorization", "Bearer $storedToken")
        .build()
}


// CHECKING IF USER IS LOGGED IN
// ==============================
if (preferencesManager.hasAuthToken()) {
    // User has a token
}

if (preferencesManager.isLoggedIn()) {
    // User is fully logged in (has token and organizer info)
}


// STORING ORGANIZER INFORMATION
// ==============================
preferencesManager.saveOrganizerInfo(
    id = "user_id",
    name = "John's Events",
    email = "john@example.com",
    phone = "+1234567890",
    address = "123 Main St",
    logo = "https://example.com/logo.jpg"
)


// RETRIEVING ORGANIZER INFORMATION
// =================================
val organizerId = preferencesManager.getOrganizerId()
val organizerName = preferencesManager.getOrganizerName()
val organizerEmail = preferencesManager.getOrganizerEmail()
val organizerPhone = preferencesManager.getOrganizerPhone()
val organizerAddress = preferencesManager.getOrganizerAddress()
val organizerLogo = preferencesManager.getOrganizerLogo()


// LOGGING OUT (CLEAR ALL USER DATA)
// ==================================
preferencesManager.clearAllUserData()
// Or clear just the token:
preferencesManager.clearAuthToken()

// Then navigate to login:
val intent = Intent(this, LoginActivity::class.java)
intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
startActivity(intent)


// COMPLETE EXAMPLE: LOGIN FLOW
// =============================
private fun handleLoginSuccess(token: String, organizerData: JSONObject) {
    preferencesManager.saveAuthToken(token)
    
    preferencesManager.saveOrganizerInfo(
        id = organizerData.optString("_id"),
        name = organizerData.optString("name"),
        email = organizerData.optString("email"),
        phone = organizerData.optString("phone"),
        address = organizerData.optString("address"),
        logo = organizerData.optString("logo")
    )
    
    // Navigate to main activity
    val intent = Intent(this, MainActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
}


// COMPLETE EXAMPLE: MAKING AUTHENTICATED API CALLS
// =================================================
private fun fetchDataFromApi() {
    val token = preferencesManager.getAuthToken()
    
    if (token == null) {
        // User not authenticated, redirect to login
        startActivity(Intent(this, LoginActivity::class.java))
        return
    }
    
    // Make authenticated request
    val request = Request.Builder()
        .url("https://api.example.com/data")
        .addHeader("Authorization", "Bearer $token")
        .get()
        .build()
    
    // Execute request...
}


// RECOMMENDED PRACTICES
// =====================
// 1. Always check if token exists before using it
// 2. Use preferencesManager.isLoggedIn() to check full auth state
// 3. Clear all data on logout
// 4. Don't store sensitive data beyond the token itself
// 5. Initialize PreferencesManager once and reuse the instance
