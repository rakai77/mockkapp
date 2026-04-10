package com.example.mockapp.data.repository

import com.example.mockapp.data.api.ApiService
import com.example.mockapp.data.model.*
import com.example.mockapp.utils.Resource

class AuthRepository(private val apiService: ApiService) {

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("Login gagal: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun sendOtp(email: String): Resource<OtpSendResponse> {
        return try {
            val response = apiService.sendOtp(OtpSendRequest(email))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("Gagal kirim OTP: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun verifyOtp(email: String, otp: String): Resource<OtpResponse> {
        return try {
            val response = apiService.verifyOtp(OtpRequest(email, otp))
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("OTP tidak valid: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }
}
