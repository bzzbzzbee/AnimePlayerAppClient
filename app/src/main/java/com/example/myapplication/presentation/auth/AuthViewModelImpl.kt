package com.example.myapplication.presentation.auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.example.myapplication.domain.model.AppError
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.presentation.auth.AuthViewModel.Intent
import com.example.myapplication.presentation.auth.AuthViewModel.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModelImpl(
    componentContext: ComponentContext,
    private val authRepository: AuthRepository,
    private val onFinished: () -> Unit
) : AuthViewModel, ComponentContext by componentContext {

    private val scope = coroutineScope()
    private val _state = MutableStateFlow(State())
    override val state: StateFlow<State> = _state.asStateFlow()

    override fun onIntent(intent: Intent) {
        when (intent) {
            is Intent.OnCodeReceived -> {
                if (_state.value.isLoading) return

                scope.launch {
                    _state.value = _state.value.copy(isLoading = true, error = null)

                    authRepository.authenticateWithCode(intent.code)
                        .onSuccess {
                            _state.value = _state.value.copy(isLoading = false, isSuccess = true)
                            onFinished()
                        }
                        .onFailure { exception ->
                            val error =
                                exception as? AppError ?: AppError.Unknown("Ошибка авторизации")
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = error.localizedMessageText
                            )
                        }
                }
            }

            Intent.ClickBack -> onFinished()
        }
    }
}