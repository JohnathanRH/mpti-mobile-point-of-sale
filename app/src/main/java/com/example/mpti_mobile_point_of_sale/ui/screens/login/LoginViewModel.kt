package com.example.mpti_mobile_point_of_sale.ui.screens.login

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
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
        var isValid = true
        val currentState = _state.value

        // Validate Email format
        val emailValid = currentState.email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(currentState.email).matches()
        val emailError = if (emailValid) null else "Invalid email address"
        if (!emailValid) isValid = false

        // Validate Password format
        val passwordValid = currentState.password.isNotBlank()
        val passwordError = if (passwordValid) null else "Password cannot be empty"
        if (!passwordValid) isValid = false

        _state.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                loginError = null
            )
        }

        if (isValid) {
            val db = com.example.mpti_mobile_point_of_sale.data.local.PosDatabase.getDatabase(context)
            val user = db.penggunaDao().findByEmail(currentState.email)

            if (user != null && user.password == currentState.password) {
                // Successful login
                val sessionManager = SessionManager(context)
                sessionManager.saveSession(user.penggunaId, user.tokoId)
                return true
            } else {
                // Failed login
                _state.update { it.copy(loginError = "Invalid email or password") }
                return false
            }
        }

        return false
    }
}
