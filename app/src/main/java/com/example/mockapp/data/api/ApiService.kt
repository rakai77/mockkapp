package com.example.mockapp.data.api

import com.example.mockapp.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/otp/send")
    suspend fun sendOtp(
        @Body request: OtpSendRequest
    ): Response<OtpSendResponse>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Body request: OtpRequest
    ): Response<OtpResponse>
}
