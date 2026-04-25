package com.thrillathon.tenant.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val phone: String = "",
    val visitCount: Int = 0
)
