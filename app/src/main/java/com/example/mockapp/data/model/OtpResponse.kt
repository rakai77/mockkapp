package com.example.mockapp.data.model

data class OtpResponse(
    val success: Boolean,
    val message: String,
    val verified: Boolean = false
)
