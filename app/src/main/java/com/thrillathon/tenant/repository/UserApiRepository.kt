package com.thrillathon.tenant.repository

import android.util.Log
import com.thrillathon.tenant.api.ApiConstants
import com.thrillathon.tenant.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class UserApiRepository(private val token: String) {

    private val baseUrl = ApiConstants.BASE_URL
    private val TAG = "UserApiRepository"

    fun getTenantUsers(
        tenantId: String,
        onSuccess: (List<User>) -> Unit,
        onError: (String) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val urlString = "$baseUrl/api/tenant/$tenantId/users"
                Log.d(TAG, "Fetching users from: $urlString")
                
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.setRequestProperty("Content-Type", "application/json")
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                Log.d(TAG, "Connecting...")
                val responseCode = connection.responseCode
                Log.d(TAG, "Response code: $responseCode")
                
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = reader.readText()
                    reader.close()
                    Log.d(TAG, "Response received: ${response.take(200)}...")

                    val users = parseUsersResponse(response)
                    Log.d(TAG, "Parsed ${users.size} users")
                    CoroutineScope(Dispatchers.Main).launch {
                        onSuccess(users)
                    }
                } else {
                    val errorMessage = "HTTP Error: $responseCode"
                    Log.e(TAG, errorMessage)
                    CoroutineScope(Dispatchers.Main).launch {
                        onError(errorMessage)
                    }
                }
            } catch (e: Exception) {
                val errorMsg = "Error: ${e.message} | ${e.javaClass.simpleName}"
                Log.e(TAG, errorMsg, e)
                CoroutineScope(Dispatchers.Main).launch {
                    onError(errorMsg)
                }
            }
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
            e.printStackTrace()
            emptyList()
        }
    }
}
