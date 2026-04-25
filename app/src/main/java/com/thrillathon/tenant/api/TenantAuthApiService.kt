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
 * API service for tenant authentication operations
 * Handles login, register, OTP operations
 */
class TenantAuthApiService {

    private val baseUrl = ApiConstants.BASE_URL

    private val TAG = "TenantAuthApiService"

    /**
     * Login with email and password
     */
    suspend fun login(email: String, password: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/login"
            Log.d(TAG, "Login Request URL: $urlString")
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val json = JSONObject().apply {
                put("email", email)
                put("password", password)
            }
            Log.d(TAG, "Login Request Body: $json")
            
            connection.outputStream.use { os ->
                os.write(json.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Login Response Code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = readResponse(connection)
                Log.d(TAG, "Login Full Response: $response")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Login Error Response: $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login Exception: ${e.message}", e)
            null
        }
    }

    /**
     * Request OTP for phone and tenantId
     */
    suspend fun requestOtp(phone: String, tenantId: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/register-or-login"
            Log.d(TAG, "Request OTP URL: $urlString")
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val json = JSONObject().apply {
                put("phone", phone)
                put("tenantId", tenantId)
            }
            Log.d(TAG, "Request OTP Body: $json")
            
            connection.outputStream.use { os ->
                os.write(json.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Request OTP Response Code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 201) {
                val response = readResponse(connection)
                Log.d(TAG, "Request OTP Full Response: $response")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Request OTP Error Response: $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Request OTP Exception: ${e.message}", e)
            null
        }
    }

    /**
     * Verify OTP and complete registration/login
     */
    suspend fun verifyOtpAndRegister(phone: String, tenantId: String, code: String, fullname: String? = null): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/tenant/verify-otp-and-register"
            Log.d(TAG, "Verify OTP URL: $urlString")
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val json = JSONObject().apply {
                put("phone", phone)
                put("tenantId", tenantId)
                put("code", code)
                if (!fullname.isNullOrEmpty()) {
                    put("fullname", fullname)
                }
            }
            Log.d(TAG, "Verify OTP Body: $json")
            
            connection.outputStream.use { os ->
                os.write(json.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Verify OTP Response Code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 201) {
                val response = readResponse(connection)
                Log.d(TAG, "Verify OTP Full Response: $response")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Verify OTP Error Response: $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Verify OTP Exception: ${e.message}", e)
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
