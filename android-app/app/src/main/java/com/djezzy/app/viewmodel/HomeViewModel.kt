package com.djezzy.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.djezzy.app.data.local.CooldownManager
import com.djezzy.app.data.local.TokenManager
import com.djezzy.app.data.models.*
import com.djezzy.app.data.repository.DjezzyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    val repo             = DjezzyRepository()
    val tokenManager     = TokenManager(app)
    val cooldownManager  = CooldownManager(app)

    val session: StateFlow<UserSession?> = tokenManager.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ─── Balance ─────────────────────────────────────────────────────────────

    private val _balanceState = MutableStateFlow<UiState<BalanceInfo>>(UiState.Idle)
    val balanceState: StateFlow<UiState<BalanceInfo>> = _balanceState.asStateFlow()

    fun loadBalance() {
        val s = session.value ?: return
        viewModelScope.launch {
            _balanceState.value = UiState.Loading
            repo.getBalanceInfo(s.msisdn, s.accessToken).fold(
                onSuccess = { _balanceState.value = UiState.Success(it) },
                onFailure = { _balanceState.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    // ─── Walk 2Go ────────────────────────────────────────────────────────────

    private val _walkState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val walkState: StateFlow<UiState<String>> = _walkState.asStateFlow()

    fun activateWalk2Go() {
        val s   = session.value ?: return
        val key = cooldownManager.serviceKey("walk_2go")
        val cd  = cooldownManager.check(s.msisdn, key)
        if (cd.active) { _walkState.value = UiState.Error(cd.message); return }

        viewModelScope.launch {
            _walkState.value = UiState.Loading
            repo.activateWalk2Go(s.msisdn, s.accessToken).fold(
                onSuccess = {
                    cooldownManager.set(s.msisdn, key)
                    _walkState.value = UiState.Success(it)
                },
                onFailure = { _walkState.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun resetWalkState() { _walkState.value = UiState.Idle }

    // ─── Paid Offers ─────────────────────────────────────────────────────────

    private val _offerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val offerState: StateFlow<UiState<String>> = _offerState.asStateFlow()

    fun activateOffer(offer: Offer) {
        val s   = session.value ?: return
        val key = cooldownManager.serviceKey("paid_offer", offer.code)
        val cd  = cooldownManager.check(s.msisdn, key)
        if (cd.active) { _offerState.value = UiState.Error(cd.message); return }

        viewModelScope.launch {
            _offerState.value = UiState.Loading
            repo.activatePaidOffer(s.msisdn, s.accessToken, offer).fold(
                onSuccess = {
                    cooldownManager.set(s.msisdn, key)
                    _offerState.value = UiState.Success(it)
                },
                onFailure = { _offerState.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun resetOfferState() { _offerState.value = UiState.Idle }

    // ─── MGM ─────────────────────────────────────────────────────────────────

    private val _mgmState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val mgmState: StateFlow<UiState<String>> = _mgmState.asStateFlow()

    fun sendMgmInvite(receiverPhone: String) {
        val s   = session.value ?: return
        val key = cooldownManager.serviceKey("mgm")
        val cd  = cooldownManager.check(s.msisdn, key)
        if (cd.active) { _mgmState.value = UiState.Error(cd.message); return }

        viewModelScope.launch {
            _mgmState.value = UiState.Loading
            repo.sendMgmInvitation(s.msisdn, s.accessToken, receiverPhone).fold(
                onSuccess = {
                    cooldownManager.set(s.msisdn, key)
                    _mgmState.value = UiState.Success(it)
                },
                onFailure = { _mgmState.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun activateMgmReward() {
        val s = session.value ?: return
        viewModelScope.launch {
            _mgmState.value = UiState.Loading
            repo.activateMgmReward(s.msisdn, s.accessToken).fold(
                onSuccess = { _mgmState.value = UiState.Success(it) },
                onFailure = { _mgmState.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun resetMgmState() { _mgmState.value = UiState.Idle }

    // ─── Migration ────────────────────────────────────────────────────────────

    private val _migrationOptions = MutableStateFlow<UiState<List<MigrationOption>>>(UiState.Idle)
    val migrationOptions: StateFlow<UiState<List<MigrationOption>>> = _migrationOptions.asStateFlow()

    private val _migrationResult = MutableStateFlow<UiState<String>>(UiState.Idle)
    val migrationResult: StateFlow<UiState<String>> = _migrationResult.asStateFlow()

    fun loadMigrationOptions() {
        val s = session.value ?: return
        viewModelScope.launch {
            _migrationOptions.value = UiState.Loading
            repo.getMigrationOptions(s.msisdn, s.accessToken).fold(
                onSuccess = { _migrationOptions.value = UiState.Success(it) },
                onFailure = { _migrationOptions.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun executeMigration(option: MigrationOption) {
        val s   = session.value ?: return
        val key = cooldownManager.serviceKey("migration")
        val cd  = cooldownManager.check(s.msisdn, key)
        if (cd.active) { _migrationResult.value = UiState.Error(cd.message); return }

        viewModelScope.launch {
            _migrationResult.value = UiState.Loading
            repo.executeMigration(s.msisdn, s.accessToken, option.id).fold(
                onSuccess = {
                    cooldownManager.set(s.msisdn, key)
                    _migrationResult.value = UiState.Success(it)
                },
                onFailure = { _migrationResult.value = UiState.Error(it.message ?: "خطأ") }
            )
        }
    }

    fun resetMigrationResult() { _migrationResult.value = UiState.Idle }
}
