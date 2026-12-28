package com.hakankuru.utep_android.core.di

import com.hakankuru.utep_android.BuildConfig
import com.hakankuru.utep_android.core.network.AuthInterceptor
import com.hakankuru.utep_android.core.network.TokenAuthenticator
import com.hakankuru.utep_android.core.network.createHttpClient
import com.hakankuru.utep_android.core.network.createRetrofit
import com.hakankuru.utep_android.features.admin.data.AdminApi
import com.hakankuru.utep_android.features.auth.data.AuthApi
import com.hakankuru.utep_android.features.auth.data.EmailVerificationApi
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationsApi
import com.hakankuru.utep_android.features.clubs.data.ClubMembersApi
import com.hakankuru.utep_android.features.applications.data.ApplicationsApi
import com.hakankuru.utep_android.features.attendance.data.AttendanceApi
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationsApi
import com.hakankuru.utep_android.features.events.data.EventsApi
import com.hakankuru.utep_android.features.universities.data.UniversityApi
import com.hakankuru.utep_android.features.users.data.UsersApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    @PublicRetrofit
    fun providePublicRetrofit(json: Json): Retrofit =
        createRetrofit(BuildConfig.API_BASE_URL, createHttpClient(), json)

    @Provides
    @Singleton
    @AuthedRetrofit
    fun provideAuthedRetrofit(
        json: Json,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): Retrofit {
        val client = createHttpClient().newBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
        return createRetrofit(BuildConfig.API_BASE_URL, client, json)
    }

    @Provides
    @Singleton
    fun provideAuthApi(@PublicRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideUniversityApi(@PublicRetrofit retrofit: Retrofit): UniversityApi =
        retrofit.create(UniversityApi::class.java)

    @Provides
    @Singleton
    fun provideEmailVerificationApi(@AuthedRetrofit retrofit: Retrofit): EmailVerificationApi =
        retrofit.create(EmailVerificationApi::class.java)

    @Provides
    @Singleton
    fun provideUsersApi(@AuthedRetrofit retrofit: Retrofit): UsersApi =
        retrofit.create(UsersApi::class.java)

    @Provides
    @Singleton
    fun provideClubApplicationsApi(@AuthedRetrofit retrofit: Retrofit): ClubApplicationsApi =
        retrofit.create(ClubApplicationsApi::class.java)

    @Provides
    @Singleton
    fun provideClubMembersApi(@AuthedRetrofit retrofit: Retrofit): ClubMembersApi =
        retrofit.create(ClubMembersApi::class.java)

    @Provides
    @Singleton
    fun provideAttendanceApi(@AuthedRetrofit retrofit: Retrofit): AttendanceApi =
        retrofit.create(AttendanceApi::class.java)

    @Provides
    @Singleton
    fun provideManagerApplicationsApi(@AuthedRetrofit retrofit: Retrofit): ManagerApplicationsApi =
        retrofit.create(ManagerApplicationsApi::class.java)

    @Provides
    @Singleton
    fun provideApplicationsApi(@AuthedRetrofit retrofit: Retrofit): ApplicationsApi =
        retrofit.create(ApplicationsApi::class.java)

    @Provides
    @Singleton
    fun provideEventsApi(@AuthedRetrofit retrofit: Retrofit): EventsApi =
        retrofit.create(EventsApi::class.java)

    @Provides
    @Singleton
    fun provideAdminApi(@AuthedRetrofit retrofit: Retrofit): AdminApi =
        retrofit.create(AdminApi::class.java)
}
