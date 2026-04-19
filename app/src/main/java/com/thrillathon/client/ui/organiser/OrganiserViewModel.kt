package com.thrillathon.client.ui.organiser

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.thrillathon.client.model.Organiser
import com.thrillathon.client.utils.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class OrganiserViewModel(application: Application) : AndroidViewModel(application) {

    private val _organizer = MutableLiveData<Organiser>()
    val organiser: LiveData<Organiser> = _organizer

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val client = OkHttpClient()
    private val BASE_URL = "https://backendmongo-tau.vercel.app"
    private val PROFILE_ENDPOINT = "/api/organizers/auth/profile"
    private val preferencesManager = PreferencesManager(application)
    private val TAG = "OrganiserViewModel"

    fun loadOrganizer() {
        Log.d(TAG, "loadOrganizer() called")
        val token = preferencesManager.getAuthToken()?.trim()
        Log.d(TAG, "Token from preferences: ${if (token.isNullOrEmpty()) "NULL/EMPTY" else "EXISTS (${token?.take(10)}...)"}")

        if (token.isNullOrEmpty()) {
            val errorMsg = "Not authenticated - No token found"
            Log.e(TAG, errorMsg)
            _error.value = errorMsg
            return
        }

        _loading.value = true
        viewModelScope.launch {
            try {
                Log.d(TAG, "Fetching organizer profile...")
                val result = fetchProfile(token)
                if (result != null) {
                    Log.d(TAG, "Organizer fetched successfully: ${result.name}")
                    _organizer.value = result
                    _error.value = null
                } else {
                    val errorMsg = "Failed to load profile - result was null"
                    Log.e(TAG, errorMsg)
                    _error.postValue(errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Exception: ${e.message}"
                Log.e(TAG, errorMsg, e)
                _error.postValue(errorMsg)
            } finally {
                _loading.postValue(false)
            }
        }
    }

    private suspend fun fetchProfile(token: String): Organiser? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "$BASE_URL$PROFILE_ENDPOINT"
                Log.d(TAG, "Making request to: $url")
                
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $token")
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                Log.d(TAG, "Response code: ${response.code}")
                
                val body = response.body?.string()
                if (!response.isSuccessful) {
                    Log.e(TAG, "API Error: ${response.code} - $body")
                    return@withContext null
                }

                Log.d(TAG, "Response body length: ${body?.length}")
                if (body == null) {
                    Log.e(TAG, "Response body is null")
                    return@withContext null
                }
                
                Log.d(TAG, "Response body: $body")
                
                val json = JSONObject(body)
                val org = json.optJSONObject("data")?.optJSONObject("organizer")
                if (org == null) {
                    Log.e(TAG, "Could not extract organizer object from response")
                    return@withContext null
                }

                Organiser(
                    name = org.optString("name", "Unknown"),
                    email = org.optString("email", ""),
                    phone = org.optString("phone", ""),
                    address = org.optString("address", ""),
                    website = org.optString("website", ""),
                    description = org.optString("description", ""),
                    contactPerson = org.optString("contactPerson", ""),
                    status = org.optString("status", "active"),
                    totalRevenue = org.optInt("totalRevenue", 0),
                    totalEvents = org.optInt("totalEvents", 0),
                    activeEvents = org.optInt("activeEvents", 0),
                    joinDate = org.optString("joinDate", "")
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception in fetchProfile: ${e.message}", e)
                null
            }
        }
    }
}
