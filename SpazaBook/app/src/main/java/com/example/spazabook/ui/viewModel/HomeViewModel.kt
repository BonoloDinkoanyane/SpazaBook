package com.example.spazabook.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.remote.dto.DashboardResponse
import com.example.spazabook.data.repository.DashboardRepository
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

class HomeViewModel(
    private val repo: DashboardRepository
) : ViewModel() {

    private val _dashboard = MutableLiveData<DashboardResponse>()
    val dashboard: LiveData<DashboardResponse>
        get() = _dashboard

    fun loadDashboard() {
        viewModelScope.launchSafe {
            try {
                val data = repo.getDashboard()
                _dashboard.postValue(data)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
