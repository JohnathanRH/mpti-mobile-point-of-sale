package com.example.mpti_mobile_point_of_sale.ui.screens.createkasir

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.room.withTransaction
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.Kasir
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class CreateKasirState(
    val kodeReferalKasir: String = "",
    val password: String = "",
    val pin: String = "",
    val nama: String = "",
    val alamat: String = "",
    val email: String = "",
    val nomorTelephone: String = "",
    val passwordError: String? = null,
    val pinError: String? = null,
    val submitError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)

class CreateNewKasirViewModel : ViewModel() {
    private val _state = MutableStateFlow(CreateKasirState())
    val state: StateFlow<CreateKasirState> = _state.asStateFlow()

    init {
        generateNewReferralCode()
    }

    suspend fun resetFormAndGenerateCode(context: Context? = null) {
        val newCode = if (context != null) {
            generateUniqueReferralCode(context)
        } else {
            generateReferralCode()
        }
        _state.value = CreateKasirState(kodeReferalKasir = newCode)
    }

    fun generateNewReferralCode() {
        val code = generateReferralCode()
        _state.update { it.copy(kodeReferalKasir = code) }
    }

    private suspend fun generateUniqueReferralCode(context: Context): String {
        val db = PosDatabase.getDatabase(context)
        var code: String
        do {
            code = generateReferralCode()
            val existing = db.kasirDao().findByKodeReferal(code)
        } while (existing != null)
        return code
    }

    private fun generateReferralCode(): String {
        val charPool = "abcdefghijklmnopqrstuvwxyz0123456789"
        return (1..12)
            .map { Random.nextInt(0, charPool.length) }
            .map(charPool::get)
            .joinToString("")
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, passwordError = null, submitError = null) }
    }

    fun onPinChange(pin: String) {
        val cleanPin = pin.filter { it.isDigit() }.take(6)
        _state.update { it.copy(pin = cleanPin, pinError = null, submitError = null) }
    }

    fun onNamaChange(nama: String) {
        _state.update { it.copy(nama = nama, submitError = null) }
    }

    fun onAlamatChange(alamat: String) {
        _state.update { it.copy(alamat = alamat, submitError = null) }
    }

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, submitError = null) }
    }

    fun onNomorTelephoneChange(nomorTelephone: String) {
        _state.update { it.copy(nomorTelephone = nomorTelephone, submitError = null) }
    }

    suspend fun validateAndSubmit(context: Context): Boolean {
        val current = _state.value

        if (current.password.isBlank()) {
            _state.update { it.copy(passwordError = "Password is required") }
            return false
        }
        if (current.password.length < 6) {
            _state.update { it.copy(passwordError = "Password must be at least 6 characters") }
            return false
        }

        if (current.pin.isBlank()) {
            _state.update { it.copy(pinError = "PIN is required") }
            return false
        }
        if (current.pin.length != 6) {
            _state.update { it.copy(pinError = "PIN must be a 6-digit number") }
            return false
        }

        _state.update { it.copy(isLoading = true, submitError = null) }

        val sessionManager = SessionManager(context)
        val tokoId = sessionManager.getTokoId()

        if (tokoId.isNullOrBlank()) {
            _state.update {
                it.copy(
                    isLoading = false,
                    submitError = "No active shop session found. Please log in again.",
                )
            }
            return false
        }

        return try {
            val db = PosDatabase.getDatabase(context)
            val newKasir = Kasir(
                tokoId = tokoId,
                kodeReferalKasir = current.kodeReferalKasir,
                password = current.password,
                pin = current.pin,
            )

            db.withTransaction {
                val generatedKasirId = db.kasirDao().insert(newKasir)
                val profile = Profile(
                    kasirId = generatedKasirId,
                    nama = current.nama,
                    alamat = current.alamat,
                    email = current.email.ifBlank { null },
                    nomorTelephone = current.nomorTelephone.ifBlank { null },
                )
                db.profileDao().insert(profile)
            }

            _state.update { it.copy(isLoading = false, isSuccess = true) }
            true
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    submitError = e.localizedMessage ?: "Failed to create cashier",
                )
            }
            false
        }
    }
}
