package com.hakankuru.utep_android.core.di

import com.google.firebase.auth.FirebaseAuth
import com.hakankuru.utep_android.core.auth.FirebaseAuthClient
import com.hakankuru.utep_android.core.auth.FirebaseAuthGateway
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FirebaseAuthBindings {

    @Binds
    abstract fun bindFirebaseAuthGateway(impl: FirebaseAuthClient): FirebaseAuthGateway

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    }
}
