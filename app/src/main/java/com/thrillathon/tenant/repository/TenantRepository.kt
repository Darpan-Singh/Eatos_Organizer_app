package com.thrillathon.tenant.repository

import android.util.Log
import com.thrillathon.tenant.api.TenantApiService
import org.json.JSONObject

/**
 * Repository for tenant profile and settings operations
 */
class TenantRepository(private val token: String) {

    private val apiService = TenantApiService(token)
    private val TAG = "TenantRepository"

    /**
     * Get tenant profile information
     */
    suspend fun getTenantProfile(tenantId: String): Result<JSONObject> {
        return try {
            val response = apiService.getTenantProfile(tenantId)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Get profile failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get profile error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Update tenant profile
     */
    suspend fun updateTenantProfile(tenantId: String, profileData: JSONObject): Result<JSONObject> {
        return try {
            val response = apiService.updateTenantProfile(tenantId, profileData)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Update profile failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Update profile error: ${e.message}", e)
            Result.failure(e)
        }
    }
}
