package com.thrillathon.tenant.model

import kotlinx.serialization.Serializable

@Serializable
data class TenantRegistrationRequest(
    val phone: String,
    val tenantId: String
)

@Serializable
data class TenantRegistrationResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TenantData? = null
)

@Serializable
data class TenantData(
    val tenantId: String = "",
    val name: String = "",
    val phone: String = ""
)

@Serializable
data class OTPVerificationRequest(
    val phone: String,
    val tenantId: String,
    val code: String
)

@Serializable
data class OTPVerificationResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TenantData? = null
)

@Serializable
data class TenantLoginRequest(
    val phone: String,
    val tenantId: String
)

@Serializable
data class TenantLoginResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: TenantLoginData? = null
)

@Serializable
data class TenantLoginData(
    val tenantId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val type: String = "",
    val plan: String = "",
    val status: String = "",
    val token: String = "",
    val tokenType: String = "Bearer",
    val expiresIn: String = ""
)
