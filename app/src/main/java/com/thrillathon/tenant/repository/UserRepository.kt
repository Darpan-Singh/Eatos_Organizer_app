package com.thrillathon.tenant.repository

import android.util.Log
import com.thrillathon.tenant.api.UserApiService
import com.thrillathon.tenant.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONObject

/**
 * Repository for user/guest operations
 * Handles fetching users, adding guests, etc.
 */
class UserRepository(private val token: String) {

    private val apiService = UserApiService(token)
    private val TAG = "UserRepository"

    /**
     * Get all users for a tenant
     */
    suspend fun getTenantUsers(tenantId: String): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTenantUsers(tenantId)
            if (response != null) {
                val users = parseUsersResponse(response.toString())
                Result.success(users)
            } else {
                Result.failure(Exception("Get users failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get users error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Add a new guest to the tenant
     */
    suspend fun addGuest(tenantId: String, guestData: JSONObject): Result<JSONObject> {
        return try {
            val response = apiService.addGuest(tenantId, guestData)
            if (response != null) {
                Result.success(response)
            } else {
                Result.failure(Exception("Add guest failed: Empty response"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Add guest error: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun parseUsersResponse(json: String): List<User> {
        return try {
            val jsonObject = Json.parseToJsonElement(json).jsonObject
            
            // Navigate to data.users - the API structure is: { success, message, data: { users: [...] } }
            val dataObject = jsonObject["data"]?.jsonObject ?: return emptyList()
            val usersArray = dataObject["users"]?.jsonArray ?: return emptyList()

            usersArray.map { userJson ->
                val obj = userJson.jsonObject
                User(
                    id = obj["_id"]?.jsonPrimitive?.content 
                        ?: obj["userId"]?.jsonPrimitive?.content 
                        ?: obj["id"]?.jsonPrimitive?.content 
                        ?: "",
                    name = obj["fullname"]?.jsonPrimitive?.content 
                        ?: obj["name"]?.jsonPrimitive?.content 
                        ?: "",
                    phone = obj["phone"]?.jsonPrimitive?.content ?: "",
                    visitCount = obj["visitCount"]?.jsonPrimitive?.int ?: 0
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Parse users error: ${e.message}", e)
            emptyList()
        }
    }
}
