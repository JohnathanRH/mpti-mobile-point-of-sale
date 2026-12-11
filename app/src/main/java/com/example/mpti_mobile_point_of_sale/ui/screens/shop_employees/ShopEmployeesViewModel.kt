package com.example.mpti_mobile_point_of_sale.ui.screens.shop_employees

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.KasirDenganProfile
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.Toko
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ShopEmployeesUiState(
    val toko: Toko? = null,
    val employees: List<KasirDenganProfile> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

class ShopEmployeesViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val db = PosDatabase.getDatabase(application)

    private val _uiState = MutableStateFlow(ShopEmployeesUiState())
    val uiState: StateFlow<ShopEmployeesUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val tokoId = sessionManager.getTokoId()
        if (tokoId.isNullOrBlank()) {
            _uiState.value = ShopEmployeesUiState(
                isLoading = false,
                errorMessage = "No active store session found.",
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val toko = db.tokoDao().getById(tokoId)
            _uiState.value = _uiState.value.copy(toko = toko)

            if (toko != null) {
                db.kasirDao().amatiDenganProfileByToko(toko.tokoId)
                    .catch { e ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Failed to load employees",
                        )
                    }
                    .collectLatest { list ->
                        _uiState.value = _uiState.value.copy(
                            employees = list,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Store data not found.",
                )
            }
        }
    }
}
