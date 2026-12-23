package com.hakankuru.utep_android.core.di

import javax.inject.Qualifier

// Oturum eklemeyen istemci (auth, üniversite listesi).
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class PublicRetrofit

// Access token ekleyen ve 401'de yenileyen istemci (kullanıcı ve yetkili uçlar).
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class AuthedRetrofit

// Uygulama ömrü boyunca yaşayan kapsam: ekran kapansa da biten istekler (çıkış, kayıt) tamamlanır.
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
