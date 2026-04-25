package com.thrillathon.tenant.model

data class Organiser(
    val tenantId: String,
    val name: String,
    val email: String,
    val phone: String,
    val type: String,
    val plan: String,
    val status: String
)
