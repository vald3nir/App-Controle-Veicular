package com.vald3nir.controleveicular.presentation.features.auth

import androidx.lifecycle.viewModelScope
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator.observeUserLogged
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class AuthViewModel @Inject constructor(
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val userAuthenticated: StateFlow<AuthenticatedUserDTO?> by lazy {
        observeUserLogged().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
    }
}