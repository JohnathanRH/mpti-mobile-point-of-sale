package com.example.mpti_mobile_point_of_sale.ui.screens.register

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegisterState(
    val name: String = "",
    val shopName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)

class RegisterViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()
    private val prefsName = "register_cache"

    fun loadCache(context: Context) {
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        _state.update {
            it.copy(
                name = prefs.getString("name", "") ?: "",
                shopName = prefs.getString("shopName", "") ?: "",
                email = prefs.getString("email", "") ?: "",
                phoneNumber = prefs.getString("phoneNumber", "") ?: ""
            )
        }
    }

    private fun saveCache(context: Context) {
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().apply {
            putString("name", _state.value.name)
            putString("shopName", _state.value.shopName)
            putString("email", _state.value.email)
            putString("phoneNumber", _state.value.phoneNumber)
            apply()
        }
    }

    fun onNameChange(name: String, context: Context) {
        _state.update { it.copy(name = name, nameError = null) }
        saveCache(context)
    }
    fun onShopNameChange(shopName: String, context: Context) {
        _state.update { it.copy(shopName = shopName) }
        saveCache(context)
    }
    fun onEmailChange(email: String, context: Context) {
        _state.update { it.copy(email = email, emailError = null) }
        saveCache(context)
    }
    fun onPhoneChange(phone: String, context: Context) {
        _state.update { it.copy(phoneNumber = phone, phoneError = null) }
        saveCache(context)
    }
    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, passwordError = null) }
    }
    fun onConfirmPasswordChange(confirmPassword: String) {
        _state.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null) }
    }

    suspend fun validateAndSubmit(context: Context): Boolean {
        val current = _state.value
        var valid = true
        val emailValid = Patterns.EMAIL_ADDRESS.matcher(current.email).matches()
        var emailError = if (emailValid) null else "Invalid email address"
        if (!emailValid) valid = false

        val nameValid = current.name.isNotBlank() && current.name.matches(Regex("^[a-zA-Z. ]+$"))
        val nameError = if (nameValid) null else "Name can only contain letters, spaces, and dots"
        if (!nameValid) valid = false

        val phoneValid = current.phoneNumber.isNotBlank() && current.phoneNumber.matches(Regex("^(62|0)[0-9]*$"))
        var phoneError = if (phoneValid) null else "Phone number must start with 62 or 0"
        if (!phoneValid) valid = false

        val passwordValid = current.password.length >= 6
        val passwordError = if (passwordValid) null else "Password must be at least 6 characters"
        if (!passwordValid) valid = false

        val confirmPasswordValid = current.password == current.confirmPassword
        val confirmPasswordError = if (confirmPasswordValid) null else "Passwords do not match"
        if (!confirmPasswordValid) valid = false

        if (valid) {
            val ownerDao = PosDatabase.getDatabase(context).pemilikDao()
            if (ownerDao.findByEmail(current.email) != null) {
                emailError = "Email is already registered"
                valid = false
            }
            if (ownerDao.findByNomorTelephone(current.phoneNumber) != null) {
                phoneError = "Phone number is already registered"
                valid = false
            }
        }

        _state.update {
            it.copy(
                emailError = emailError,
                nameError = nameError,
                phoneError = phoneError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
        }
        return valid
    }
}
