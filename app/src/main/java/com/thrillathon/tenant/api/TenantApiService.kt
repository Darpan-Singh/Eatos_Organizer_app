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
 * API service for tenant profile and settings operations
 */
class TenantApiService(private val token: String) {

    private val baseUrl = ApiConstants.BASE_URL
    private val TAG = "TenantApiService"

    /**
     * Get tenant profile information
     */
    suspend fun getTenantProfile(tenantId: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/$tenantId"
            Log.d(TAG, "Fetching tenant profile from: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Get profile response code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = readResponse(connection)
                Log.d(TAG, "Profile response: ${response.take(200)}")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Error fetching profile ($responseCode): $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception fetching profile: ${e.message}", e)
            null
        }
    }

    /**
     * Update tenant profile
     */
    suspend fun updateTenantProfile(tenantId: String, profileData: JSONObject): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/$tenantId"
            Log.d(TAG, "Updating tenant profile at: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "PUT"
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            connection.outputStream.use { os ->
                os.write(profileData.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Update profile response code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = readResponse(connection)
                Log.d(TAG, "Update profile response: ${response.take(200)}")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Error updating profile ($responseCode): $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating profile: ${e.message}", e)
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
