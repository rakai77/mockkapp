package com.example.mockapp.data.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val userId: String? = null
)
