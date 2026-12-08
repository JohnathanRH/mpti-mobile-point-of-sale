package com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OwnerDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val db = PosDatabase.getDatabase(application)

    private val _storeName = MutableStateFlow<String>("Store Dashboard")
    val storeName: StateFlow<String> = _storeName.asStateFlow()

    init {
        loadStoreName()
    }

    private fun loadStoreName() {
        val tokoId = sessionManager.getTokoId()
        if (tokoId != null) {
            viewModelScope.launch {
                val toko = db.tokoDao().getById(tokoId)
                if (toko != null) {
                    _storeName.value = toko.namaToko
                }
            }
        }
    }
}
