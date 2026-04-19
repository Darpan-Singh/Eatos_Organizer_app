package com.thrillathon.client.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Centralized manager for SharedPreferences operations.
 * Handles all token and user data storage/retrieval.
 */
class PreferencesManager(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "whoopie_prefs"
        
        // Token keys
        private const val AUTH_TOKEN = "auth_token"
        
        // Organizer keys
        private const val ORGANIZER_ID = "organizer_id"
        private const val ORGANIZER_NAME = "organizer_name"
        private const val ORGANIZER_EMAIL = "organizer_email"
        private const val ORGANIZER_PHONE = "organizer_phone"
        private const val ORGANIZER_ADDRESS = "organizer_address"
        private const val ORGANIZER_LOGO = "organizer_logo"
    }

    // ========== Token Methods ==========
    
    /**
     * Save authentication token
     */
    fun saveAuthToken(token: String) {
        sharedPreferences.edit().putString(AUTH_TOKEN, token).apply()
    }

    /**
     * Get authentication token
     */
    fun getAuthToken(): String? {
        return sharedPreferences.getString(AUTH_TOKEN, null)
    }

    /**
     * Check if token exists
     */
    fun hasAuthToken(): Boolean {
        return !getAuthToken().isNullOrEmpty()
    }

    /**
     * Clear authentication token
     */
    fun clearAuthToken() {
        sharedPreferences.edit().remove(AUTH_TOKEN).apply()
    }

    // ========== Organizer Methods ==========
    
    /**
     * Save organizer information
     */
    fun saveOrganizerInfo(
        id: String,
        name: String,
        email: String,
        phone: String,
        address: String,
        logo: String
    ) {
        sharedPreferences.edit().apply {
            putString(ORGANIZER_ID, id)
            putString(ORGANIZER_NAME, name)
            putString(ORGANIZER_EMAIL, email)
            putString(ORGANIZER_PHONE, phone)
            putString(ORGANIZER_ADDRESS, address)
            putString(ORGANIZER_LOGO, logo)
        }.apply()
    }

    /**
     * Get organizer ID
     */
    fun getOrganizerId(): String? {
        return sharedPreferences.getString(ORGANIZER_ID, null)
    }

    /**
     * Get organizer name
     */
    fun getOrganizerName(): String? {
        return sharedPreferences.getString(ORGANIZER_NAME, null)
    }

    /**
     * Get organizer email
     */
    fun getOrganizerEmail(): String? {
        return sharedPreferences.getString(ORGANIZER_EMAIL, null)
    }

    /**
     * Get organizer phone
     */
    fun getOrganizerPhone(): String? {
        return sharedPreferences.getString(ORGANIZER_PHONE, null)
    }

    /**
     * Get organizer address
     */
    fun getOrganizerAddress(): String? {
        return sharedPreferences.getString(ORGANIZER_ADDRESS, null)
    }

    /**
     * Get organizer logo
     */
    fun getOrganizerLogo(): String? {
        return sharedPreferences.getString(ORGANIZER_LOGO, null)
    }

    // ========== Utility Methods ==========
    
    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return hasAuthToken() && getOrganizerId() != null
    }

    /**
     * Clear all user data (logout)
     */
    fun clearAllUserData() {
        sharedPreferences.edit().clear().apply()
    }
}
