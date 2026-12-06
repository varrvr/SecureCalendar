package com.example.calendar.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.domain.model.LocalAccount
import com.example.calendar.domain.model.LocalAuthResult
import com.example.calendar.domain.model.LocalAuthFailure
import com.example.calendar.domain.repository.LocalAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.example.calendar.R

data class AuthOperationState(
    val isLoading: Boolean = false,
    val errorRes: Int? = null,
    val account: LocalAccount? = null
)

class LocalAuthViewModel(private val repository: LocalAuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthOperationState())
    val state = _state.asStateFlow()

    fun login(username: String, password: String) = runAuth(password) {
        repository.login(username, it)
    }

    fun register(displayName: String, username: String, password: String) = runAuth(password) {
        repository.register(displayName, username, it)
    }

    private fun runAuth(password: String, operation: suspend (CharArray) -> LocalAuthResult) {
        if (_state.value.isLoading) return
        _state.value = AuthOperationState(isLoading = true)
        viewModelScope.launch {
            val passwordChars = password.toCharArray()
            try {
                when (val result = operation(passwordChars)) {
                    is LocalAuthResult.Success -> _state.value = AuthOperationState(account = result.account)
                    LocalAuthResult.InvalidCredentials -> _state.value = AuthOperationState(errorRes = R.string.auth_invalid_credentials)
                    LocalAuthResult.UsernameTaken -> _state.value = AuthOperationState(errorRes = R.string.auth_username_taken)
                    is LocalAuthResult.Failure -> _state.value = AuthOperationState(errorRes = when (result.reason) {
                        LocalAuthFailure.INVALID_INPUT -> R.string.auth_invalid_input
                        LocalAuthFailure.TOO_MANY_ATTEMPTS -> R.string.auth_too_many_attempts
                    })
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.value = AuthOperationState(errorRes = R.string.auth_operation_failed)
            } finally {
                passwordChars.fill('\u0000')
            }
        }
    }

    fun consumeResult() { _state.value = AuthOperationState() }
}
