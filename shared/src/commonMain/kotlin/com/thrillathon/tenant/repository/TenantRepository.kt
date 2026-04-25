package com.thrillathon.tenant.repository

import com.thrillathon.tenant.api.ApiConstants
import com.thrillathon.tenant.model.TenantRegistrationRequest
import com.thrillathon.tenant.model.TenantRegistrationResponse
import com.thrillathon.tenant.model.OTPVerificationRequest
import com.thrillathon.tenant.model.OTPVerificationResponse
import com.thrillathon.tenant.model.TenantLoginRequest
import com.thrillathon.tenant.model.TenantLoginResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*

class TenantRepository {
    
    private val client = HttpClient {
        install(ContentNegotiation) {
            json()
        }
    }

    private val BASE_URL = ApiConstants.BASE_URL

    /**
     * Register or login a tenant
     * @param phone The phone number
     * @param tenantId The tenant ID from shared preferences
     * @return TenantRegistrationResponse with success status
     */
    suspend fun registerOrLoginTenant(
        phone: String,
        tenantId: String
    ): TenantRegistrationResponse {
        return try {
            val url = "$BASE_URL/api/tenant/register-or-login"
            val request = TenantRegistrationRequest(
                phone = phone,
                tenantId = tenantId
            )
            
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<TenantRegistrationResponse>()
            
            response
        } catch (e: Exception) {
            e.printStackTrace()
            TenantRegistrationResponse(
                success = false,
                message = "Error: ${e.message}"
            )
        }
    }
    
    /**
     * Verify OTP and complete tenant registration
     * @param phone The phone number
     * @param tenantId The tenant ID
     * @param code The OTP code received by the user
     * @return OTPVerificationResponse with success status
     */
    suspend fun verifyOTPAndRegister(
        phone: String,
        tenantId: String,
        code: String
    ): OTPVerificationResponse {
        return try {
            val url = "$BASE_URL/api/tenant/verify-otp-and-register"
            val request = OTPVerificationRequest(
                phone = phone,
                tenantId = tenantId,
                code = code
            )
            
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<OTPVerificationResponse>()
            
            response
        } catch (e: Exception) {
            e.printStackTrace()
            OTPVerificationResponse(
                success = false,
                message = "Error: ${e.message}"
            )
        }
    }
    
    /**
     * Login a tenant with phone and tenantId
     * @param phone The phone number
     * @param tenantId The tenant ID
     * @return TenantLoginResponse with token and tenant details
     */
    suspend fun loginTenant(
        phone: String,
        tenantId: String
    ): TenantLoginResponse {
        return try {
            val url = "$BASE_URL/api/tenant/login"
            val request = TenantLoginRequest(
                phone = phone,
                tenantId = tenantId
            )
            
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<TenantLoginResponse>()
            
            response
        } catch (e: Exception) {
            e.printStackTrace()
            TenantLoginResponse(
                success = false,
                message = "Error: ${e.message}"
            )
        }
    }
}
