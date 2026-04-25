package com.thrillathon.tenant.api

/**
 * Centralized API constants for the application, shared across modules.
 */
object ApiConstants {
    const val BASE_URL = "https://api.thrillathon.co.in"
    
    // Common endpoints
    const val LOGIN_URL = "$BASE_URL/api/tenant/login"
    const val OTP_URL = "$BASE_URL/api/tenant/register-or-login"
    const val VERIFY_OTP_URL = "$BASE_URL/api/tenant/verify-otp-and-register"
    const val UPLOAD_URL = "$BASE_URL/api/upload"
}
