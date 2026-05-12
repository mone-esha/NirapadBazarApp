package com.example.nirapodbazar.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nirapodbazar.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel()
{
    private val authRepository = AuthRepository()
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    init
    {
        _state.value = _state.value.copy(
            isLoggedIn = authRepository.getCurrentUser() != null
        )
    }

    fun login(email: String, password: String)
    {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess =
                    {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )
                },
                onFailure =
                    {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Login failed"
                    )
                }
            )
        }
    }

    fun register(email: String, password: String, name: String)
    {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.register(email, password, name)
            result.fold(
                onSuccess =
                    {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )
                },
                onFailure =
                    {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Registration failed"
                    )
                }
            )
        }
    }

    fun logout()
    {
        authRepository.logout()
        _state.value = AuthState()
    }
}