package com.thrillathon.tenant.api

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * API service for user-related operations
 * Handles fetching users, user details, etc.
 */
class UserApiService(private val token: String) {

    private val baseUrl = ApiConstants.BASE_URL


    private val TAG = "UserApiService"

    /**
     * Get all users for a tenant
     */
    suspend fun getTenantUsers(tenantId: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/$tenantId/users"
            Log.d(TAG, "Fetching users from: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            Log.d(TAG, "Connecting to fetch users...")
            val responseCode = connection.responseCode
            Log.d(TAG, "Response code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = readResponse(connection)
                Log.d(TAG, "Users response received: ${response.take(200)}...")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Error fetching users ($responseCode): $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception fetching users: ${e.message}", e)
            null
        }
    }

    /**
     * Add a new guest/user to tenant
     */
    suspend fun addGuest(tenantId: String, guestData: JSONObject): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/$tenantId/guests"
            Log.d(TAG, "Adding guest to: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            connection.outputStream.use { os ->
                os.write(guestData.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Add guest response code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 201) {
                val response = readResponse(connection)
                Log.d(TAG, "Add guest response: ${response.take(200)}")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Error adding guest ($responseCode): $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception adding guest: ${e.message}", e)
            null
        }
    }

    private fun readResponse(connection: HttpURLConnection): String {
        return BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
            reader.readText()
        }
    }

    private fun readErrorResponse(connection: HttpURLConnection): String {
        return try {
            BufferedReader(InputStreamReader(connection.errorStream)).use { reader ->
                reader.readText()
            }
        } catch (e: Exception) {
            "Unknown error"
        }
    }
}
