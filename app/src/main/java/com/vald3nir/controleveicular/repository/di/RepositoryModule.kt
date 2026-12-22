package com.vald3nir.controleveicular.repository.di

import android.content.Context
import com.vald3nir.controleveicular.presentation.features.auth.startAuthActivity
import com.vald3nir.controleveicular.presentation.main.startMainActivity
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.auth.repository.AuthenticatedUserRepository
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthenticatedUserRepository(impl: AuthenticatedUserRepositoryImpl): AuthenticatedUserRepository
}

internal class AuthenticatedUserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val analytics: AnalyticsHelper,
    private val supabaseClient: SupabaseClient,
) : AuthenticatedUserRepository {

    override suspend fun updateAuthenticatedUser(authenticatedUser: AuthenticatedUserDTO?) {
        analytics.onLog("update_authenticated_user")
    }

    override fun loadAuthenticatedUser(): Flow<AuthenticatedUserDTO> = flow {
        emit(FirebaseAuthenticator.getFirebaseUser() ?: AuthenticatedUserDTO())
    }

    override suspend fun logout() {
        analytics.onLog("logout")
        FirebaseAuthenticator.disconnect()
        context.startAuthActivity()
    }

    override suspend fun onAuthenticateWithGoogle(googleIdToken: String, uuid: UUID) = supabaseClient.auth.signInWith(IDToken) {
        analytics.onLog("onAuthenticateWithGoogle")
        idToken = googleIdToken
        provider = Google
        nonce = uuid.toString()
    }
}