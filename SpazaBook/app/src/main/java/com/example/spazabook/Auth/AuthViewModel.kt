package com.example.spazabook.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.auth.AuthRepository
import com.example.spazabook.data.remote.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<NetworkResult<Unit>>(NetworkResult.Loading)
    val loginState: StateFlow<NetworkResult<Unit>> = _loginState



    fun loginWithGoogle(data: android.content.Intent) {
        viewModelScope.launchSafe {
            _loginState.value = NetworkResult.Loading
            _loginState.value = repository.loginWithGoogle(data)
        }
    }
}
