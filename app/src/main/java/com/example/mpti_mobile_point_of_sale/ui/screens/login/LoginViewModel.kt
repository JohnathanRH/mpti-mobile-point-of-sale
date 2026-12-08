package com.example.mpti_mobile_point_of_sale.ui.screens.login

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.JenisAkun
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val loginError: String? = null
)

class LoginViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, emailError = null, loginError = null) }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, passwordError = null, loginError = null) }
    }

    suspend fun validateAndLogin(context: Context): Boolean {
        val current = _state.value
        val identifierValid = current.email.isNotBlank()
        val pinValid = current.password.isNotBlank()
        _state.update {
            it.copy(
                emailError = if (identifierValid) null else "Email or referral code is required",
                passwordError = if (pinValid) null else "PIN is required",
                loginError = null
            )
        }
        if (!identifierValid || !pinValid) return false

        val db = PosDatabase.getDatabase(context)
        val owner = db.pemilikDao().findByEmail(current.email)
        if (owner != null && owner.pinHash == current.password) {
            SessionManager(context).saveSession(owner.pemilikId, owner.tokoId, JenisAkun.PEMILIK)
            return true
        }

        val kasir = db.kasirDao().findByKodeReferal(current.email)
        if (kasir != null && kasir.pinHash == current.password) {
            SessionManager(context).saveSession(kasir.kasirId, kasir.tokoId, JenisAkun.KASIR)
            return true
        }

        _state.update { it.copy(loginError = "Email/referral code or PIN is incorrect") }
        return false
    }
}
