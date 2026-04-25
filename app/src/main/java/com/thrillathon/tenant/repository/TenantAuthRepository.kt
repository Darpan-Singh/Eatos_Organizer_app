package com.thrillathon.tenant.repository

import android.util.Log
import com.thrillathon.tenant.api.TenantAuthApiService
import org.json.JSONObject

/**
 * Repository for tenant authentication operations
 * Handles login, registration, OTP verification
 */
class TenantAuthRepository {

    private val apiService = TenantAuthApiService()
    private val TAG = "TenantAuthRepository"

    /**
     * Perform login with email and password
     */
    suspend fun login(email: String, password: String): Result<JSONObject> {
        return try {
            val response = apiService.login(email, password)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Login failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Request OTP for phone and tenantId
     */
    suspend fun requestOtp(phone: String, tenantId: String): Result<JSONObject> {
        return try {
            val response = apiService.requestOtp(phone, tenantId)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Request OTP failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Request OTP error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Verify OTP and complete registration/login
     */
    suspend fun verifyOtpAndRegister(phone: String, tenantId: String, code: String, fullname: String? = null): Result<JSONObject> {
        return try {
            val response = apiService.verifyOtpAndRegister(phone, tenantId, code, fullname)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Verify OTP failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Verify OTP error: ${e.message}", e)
            Result.failure(e)
        }
    }
}
