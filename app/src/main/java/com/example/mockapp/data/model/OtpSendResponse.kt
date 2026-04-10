package com.example.mockapp.data.model

data class OtpSendResponse(
    val success: Boolean,
    val message: String,
    val expiresInSeconds: Int = 300
)
