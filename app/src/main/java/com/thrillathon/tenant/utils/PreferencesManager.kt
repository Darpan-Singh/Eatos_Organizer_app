package com.thrillathon.tenant.utils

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
        
        // Guest token key for upload API
        private const val GUEST_TOKEN = "guesttoken"
        
        // Temporary guest token keys (2 minute expiration)
        private const val TEMP_GUEST_TOKEN = "temp_guest_token"
        private const val TEMP_GUEST_TOKEN_TIMESTAMP = "temp_guest_token_timestamp"
        private const val TEMP_TOKEN_EXPIRATION_MS = 120000L // 2 minutes
        
        // Organizer keys
        private const val ORGANIZER_ID = "organizer_id"
        private const val ORGANIZER_NAME = "organizer_name"
        private const val ORGANIZER_EMAIL = "organizer_email"
        private const val ORGANIZER_PHONE = "organizer_phone"
        private const val ORGANIZER_ADDRESS = "organizer_address"
        private const val ORGANIZER_LOGO = "organizer_logo"
        
        // Tenant keys
        private const val TENANT_ID = "tenant_id"
        private const val TENANT_PHONE = "tenant_phone"
        private const val TENANT_TOKEN = "tenant_token"
        private const val TENANT_NAME = "tenant_name"
        private const val TENANT_EMAIL = "tenant_email"
        private const val TENANT_TYPE = "tenant_type"
        private const val TENANT_PLAN = "tenant_plan"
        private const val TENANT_STATUS = "tenant_status"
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

    // ========== Tenant Methods ==========
    
    /**
     * Save tenant ID
     */
    fun saveTenantId(tenantId: String) {
        sharedPreferences.edit().putString(TENANT_ID, tenantId).apply()
    }

    /**
     * Get tenant ID
     */
    fun getTenantId(): String? {
        return sharedPreferences.getString(TENANT_ID, null)
    }

    /**
     * Save tenant phone number
     */
    fun saveTenantPhone(phone: String) {
        sharedPreferences.edit().putString(TENANT_PHONE, phone).apply()
    }

    /**
     * Get tenant phone number
     */
    fun getTenantPhone(): String? {
        return sharedPreferences.getString(TENANT_PHONE, null)
    }

    /**
     * Save complete tenant information
     */
    fun saveTenantInfo(tenantId: String, phone: String) {
        sharedPreferences.edit().apply {
            putString(TENANT_ID, tenantId)
            putString(TENANT_PHONE, phone)
        }.apply()
    }

    /**
     * Save tenant login data with all details
     */
    fun saveTenantLoginData(
        tenantId: String,
        token: String,
        name: String,
        email: String,
        phone: String,
        type: String,
        plan: String,
        status: String
    ) {
        sharedPreferences.edit().apply {
            putString(TENANT_ID, tenantId)
            putString(TENANT_TOKEN, token)
            putString(TENANT_NAME, name)
            putString(TENANT_EMAIL, email)
            putString(TENANT_PHONE, phone)
            putString(TENANT_TYPE, type)
            putString(TENANT_PLAN, plan)
            putString(TENANT_STATUS, status)
        }.apply()
    }

    /**
     * Get tenant token
     */
    fun getTenantToken(): String? {
        return sharedPreferences.getString(TENANT_TOKEN, null)
    }

    /**
     * Get tenant name
     */
    fun getTenantName(): String? {
        return sharedPreferences.getString(TENANT_NAME, null)
    }

    /**
     * Get tenant email
     */
    fun getTenantEmail(): String? {
        return sharedPreferences.getString(TENANT_EMAIL, null)
    }

    /**
     * Get tenant type
     */
    fun getTenantType(): String? {
        return sharedPreferences.getString(TENANT_TYPE, null)
    }

    /**
     * Get tenant plan
     */
    fun getTenantPlan(): String? {
        return sharedPreferences.getString(TENANT_PLAN, null)
    }

    /**
     * Get tenant status
     */
    fun getTenantStatus(): String? {
        return sharedPreferences.getString(TENANT_STATUS, null)
    }

    // ========== Temporary Guest Token Methods (2 minute expiration) ==========

    /**
     * Save temporary guest token with timestamp (expires in 2 minutes)
     */
    fun saveTemporaryGuestToken(token: String) {
        val currentTimeMs = System.currentTimeMillis()
        sharedPreferences.edit().apply {
            putString(TEMP_GUEST_TOKEN, token)
            putLong(TEMP_GUEST_TOKEN_TIMESTAMP, currentTimeMs)
        }.apply()
    }

    /**
     * Get temporary guest token (only if not expired)
     * Returns null if expired or not found
     */
    fun getTemporaryGuestToken(): String? {
        val token = sharedPreferences.getString(TEMP_GUEST_TOKEN, null) ?: return null
        val timestamp = sharedPreferences.getLong(TEMP_GUEST_TOKEN_TIMESTAMP, 0L)
        val currentTimeMs = System.currentTimeMillis()

        // Check if token has expired (2 minutes = 120000 ms)
        if (currentTimeMs - timestamp > TEMP_TOKEN_EXPIRATION_MS) {
            // Token expired, clear it
            clearTemporaryGuestToken()
            return null
        }

        return token
    }

    /**
     * Check if temporary guest token is still valid (not expired)
     */
    fun isTemporaryGuestTokenValid(): Boolean {
        return getTemporaryGuestToken() != null
    }

    /**
     * Get remaining time for temporary guest token in milliseconds
     * Returns 0 if expired or not found
     */
    fun getTemporaryGuestTokenRemainingTime(): Long {
        val timestamp = sharedPreferences.getLong(TEMP_GUEST_TOKEN_TIMESTAMP, 0L)
        if (timestamp == 0L) return 0L

        val currentTimeMs = System.currentTimeMillis()
        val elapsed = currentTimeMs - timestamp
        val remaining = TEMP_TOKEN_EXPIRATION_MS - elapsed

        return if (remaining > 0) remaining else 0L
    }

    /**
     * Clear temporary guest token
     */
    fun clearTemporaryGuestToken() {
        sharedPreferences.edit().apply {
            remove(TEMP_GUEST_TOKEN)
            remove(TEMP_GUEST_TOKEN_TIMESTAMP)
        }.apply()
    }

    // ========== Guest Token Methods (for upload API) ==========

    /**
     * Save guest token for use in upload API
     */
    fun saveGuestToken(token: String) {
        sharedPreferences.edit().putString(GUEST_TOKEN, token).apply()
    }

    /**
     * Get guest token for upload API
     */
    fun getGuestToken(): String? {
        return sharedPreferences.getString(GUEST_TOKEN, null)
    }

    /**
     * Check if guest token exists
     */
    fun hasGuestToken(): Boolean {
        return !getGuestToken().isNullOrEmpty()
    }

    /**
     * Clear guest token
     */
    fun clearGuestToken() {
        sharedPreferences.edit().remove(GUEST_TOKEN).apply()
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
        sharedPreferences.edit().apply {
            clear()
        }.apply()
    }
}
