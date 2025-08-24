package org.mindquotes.calm.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.mindquotes.calm.AuthState

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow(AuthState.LOADING)
    val authState : StateFlow<AuthState> = _authState

    init {
        viewModelScope.launch {
            delay(2000)
            _authState.value = AuthState.LOGGED_OUT
        }
    }

    fun setLogin() {
        _authState.value = AuthState.LOGGED_IN
    }

    fun setLogout() {
        _authState.value = AuthState.LOGGED_OUT
    }

}