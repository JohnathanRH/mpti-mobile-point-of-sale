package com.example.mpti_mobile_point_of_sale.ui.screens.register

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.util.Patterns

data class RegisterState(
    val name: String = "",
    val shopName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null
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
                phoneNumber = prefs.getString("phoneNumber", "") ?: "",
                password = prefs.getString("password", "") ?: ""
            )
        }
    }

    private fun saveCache(context: Context) {
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("name", _state.value.name)
            putString("shopName", _state.value.shopName)
            putString("email", _state.value.email)
            putString("phoneNumber", _state.value.phoneNumber)
            putString("password", _state.value.password)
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

    fun onPasswordChange(password: String, context: Context) {
        _state.update { it.copy(password = password) }
        saveCache(context)
    }

    suspend fun validateAndSubmit(context: Context): Boolean {
        var isValid = true
        val currentState = _state.value

        // Validate Email
        val emailValid = Patterns.EMAIL_ADDRESS.matcher(currentState.email).matches()
        var emailError = if (emailValid) null else "Invalid email address"
        if (!emailValid) isValid = false

        // Validate Name (no special chars except dots and spaces)
        val nameRegex = Regex("^[a-zA-Z. ]+$")
        val nameValid = currentState.name.isNotBlank() && currentState.name.matches(nameRegex)
        val nameError = if (nameValid) null else "Name can only contain letters, spaces, and dots"
        if (!nameValid) isValid = false

        // Validate Phone (must start with 62 or 0)
        val phoneRegex = Regex("^(62|0)[0-9]*$")
        val phoneValid = currentState.phoneNumber.isNotBlank() && currentState.phoneNumber.matches(phoneRegex)
        var phoneError = if (phoneValid) null else "Phone number must start with 62 or 0"
        if (!phoneValid) isValid = false

        // Database checks
        if (isValid) {
            val db = com.example.mpti_mobile_point_of_sale.data.local.PosDatabase.getDatabase(context)
            
            val existingEmail = db.penggunaDao().findByEmail(currentState.email)
            if (existingEmail != null) {
                emailError = "Email is already registered"
                isValid = false
            }

            val existingPhone = db.penggunaDao().findByNomorTelepon(currentState.phoneNumber)
            if (existingPhone != null) {
                phoneError = "Phone number is already registered"
                isValid = false
            }
        }

        _state.update {
            it.copy(
                emailError = emailError,
                nameError = nameError,
                phoneError = phoneError
            )
        }

        return isValid
    }
}