package com.djezzy.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.djezzy.app.data.local.TokenManager
import com.djezzy.app.data.models.UiState
import com.djezzy.app.data.models.UserSession
import com.djezzy.app.data.repository.DjezzyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo         = DjezzyRepository()
    private val tokenManager = TokenManager(app)

    // ── Session ───────────────────────────────────────────────────────────────

    val session: StateFlow<UserSession?> = tokenManager.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ── OTP send ──────────────────────────────────────────────────────────────

    private val _sendOtpState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val sendOtpState: StateFlow<UiState<Unit>> = _sendOtpState.asStateFlow()

    private val _currentPhone = MutableStateFlow("")
    val currentPhone: StateFlow<String> = _currentPhone.asStateFlow()

    fun sendOtp(phone: String) {
        val cleaned = phone.replace(Regex("[^0-9]"), "")
        if (!cleaned.matches(Regex("^0[7][0-9]{8}$"))) {
            _sendOtpState.value = UiState.Error("رقم غير صحيح، يجب أن يبدأ بـ 07 ويكون 10 أرقام")
            return
        }
        _currentPhone.value = cleaned
        viewModelScope.launch {
            _sendOtpState.value = UiState.Loading
            repo.sendOtp(cleaned).fold(
                onSuccess = { _sendOtpState.value = UiState.Success(Unit) },
                onFailure = { _sendOtpState.value = UiState.Error(it.message ?: "خطأ غير معروف") }
            )
        }
    }

    fun resetSendOtpState() { _sendOtpState.value = UiState.Idle }

    // ── OTP verify ────────────────────────────────────────────────────────────

    private val _verifyOtpState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val verifyOtpState: StateFlow<UiState<Unit>> = _verifyOtpState.asStateFlow()

    fun verifyOtp(otp: String) {
        val phone = _currentPhone.value
        if (phone.isEmpty()) {
            _verifyOtpState.value = UiState.Error("أرسل رقم الهاتف أولاً")
            return
        }
        viewModelScope.launch {
            _verifyOtpState.value = UiState.Loading
            repo.verifyOtp(phone, otp).fold(
                onSuccess = { token ->
                    val msisdn = repo.phoneToMsisdn(phone)
                    tokenManager.saveSession(
                        UserSession(phone = phone, msisdn = msisdn, accessToken = token.accessToken)
                    )
                    _verifyOtpState.value = UiState.Success(Unit)
                },
                onFailure = { _verifyOtpState.value = UiState.Error(it.message ?: "خطأ غير معروف") }
            )
        }
    }

    fun resetVerifyState() { _verifyOtpState.value = UiState.Idle }

    // ── Logout ────────────────────────────────────────────────────────────────

    fun logout() {
        viewModelScope.launch { tokenManager.clearSession() }
    }
}
