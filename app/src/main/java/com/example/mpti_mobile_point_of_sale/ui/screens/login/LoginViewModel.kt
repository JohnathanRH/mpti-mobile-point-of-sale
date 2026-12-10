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
    val loginError: String? = null,
    val isCashier: Boolean = false
)

class LoginViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onIsCashierChange(isCashier: Boolean) {
        _state.update { it.copy(isCashier = isCashier, emailError = null, loginError = null) }
    }

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, emailError = null, loginError = null) }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, passwordError = null, loginError = null) }
    }

    suspend fun validateAndLogin(context: Context): Boolean {
        val current = _state.value
        val identifierValid = current.email.isNotBlank()
        val passwordValid = current.password.isNotBlank()
        _state.update {
            it.copy(
                emailError = if (identifierValid) null else if (current.isCashier) "Referral code is required" else "Email is required",
                passwordError = if (passwordValid) null else "Password is required",
                loginError = null
            )
        }
        if (!identifierValid || !passwordValid) return false

        val db = PosDatabase.getDatabase(context)
        
        if (current.isCashier) {
            val kasir = db.kasirDao().findByKodeReferal(current.email)
            if (kasir != null && kasir.password == current.password) {
                SessionManager(context).saveSession(kasir.kasirId, kasir.tokoId, JenisAkun.KASIR)
                return true
            }
        } else {
            val owner = db.pemilikDao().findByEmail(current.email)
            if (owner != null && owner.password == current.password) {
                SessionManager(context).saveSession(owner.pemilikId, owner.tokoId, JenisAkun.PEMILIK)
                return true
            }
        }

        _state.update { it.copy(loginError = if (current.isCashier) "Referral code or password is incorrect" else "Email or password is incorrect") }
        return false
    }
}
