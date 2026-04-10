package com.example.mockapp.ui.otp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mockapp.data.repository.AuthRepository
import com.example.mockapp.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OtpUiState(
    val otp: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val isVerified: Boolean = false,
    val otpSent: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val countdown: Int = 0  // detik hitung mundur resend
)

class OtpViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState())
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    fun onOtpChange(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(otp = value, errorMessage = null)
        }
    }

    fun sendOtp(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true, errorMessage = null)
            when (val result = repository.sendOtp(email)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        otpSent = true,
                        successMessage = result.data.message,
                        countdown = 60
                    )
                    startCountdown()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun verifyOtp(email: String) {
        val state = _uiState.value
        if (state.otp.length < 4) {
            _uiState.value = state.copy(errorMessage = "Masukkan kode OTP yang valid")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.verifyOtp(email, state.otp)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isVerified = result.data.verified,
                        successMessage = result.data.message
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = 60
            while (remaining > 0) {
                delay(1000)
                remaining--
                _uiState.value = _uiState.value.copy(countdown = remaining)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
