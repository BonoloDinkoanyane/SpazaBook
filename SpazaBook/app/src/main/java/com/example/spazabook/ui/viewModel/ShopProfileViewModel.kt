package com.example.spazabook.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.UpdateProfileRequest
import com.example.spazabook.repository.ShopProfileRepository
import com.example.spazabook.ui.Models.UiShopProfile
import com.example.spazabook.ui.Models.toUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

class ShopProfileViewModel(
    private val repo: ShopProfileRepository
) : ViewModel() {

    private val _profile = MutableStateFlow<UiShopProfile?>(null)
    val profile: StateFlow<UiShopProfile?> = _profile

    fun loadProfile() {
        viewModelScope.launchSafe {
            val result = repo.getShopProfile()
            _profile.value = result.toUi()
        }
    }
    fun updateProfile(
        ownerName: String,
        shopName: String,
        ownerPhone: String,
        language: Int
    ) {
        viewModelScope.launchSafe {

            repo.updateShopProfile(
                UpdateProfileRequest(
                    displayName = ownerName,
                    shopName = shopName,
                    phone = ownerPhone,
                    language = language
                )
            )

            loadProfile()
        }
    }
}