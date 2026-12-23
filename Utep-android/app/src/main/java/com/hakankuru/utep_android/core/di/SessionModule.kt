package com.hakankuru.utep_android.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.hakankuru.utep_android.core.network.TokenRefresher
import com.hakankuru.utep_android.core.session.SecureSessionStorage
import com.hakankuru.utep_android.core.session.SessionStorage
import com.hakankuru.utep_android.core.session.sessionDataStore
import com.hakankuru.utep_android.features.auth.data.AuthTokenRefresher
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {

    @Binds
    abstract fun bindSessionStorage(impl: SecureSessionStorage): SessionStorage

    @Binds
    abstract fun bindTokenRefresher(impl: AuthTokenRefresher): TokenRefresher

    companion object {

        @Provides
        @Singleton
        fun provideSessionDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.sessionDataStore

        // Tek iş parçacıklı: oturum yazmaları sırayla uygulanır.
        @Provides
        @Singleton
        @ApplicationScope
        fun provideApplicationScope(): CoroutineScope =
            CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    }
}
