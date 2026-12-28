# Auth

## Kapsam

Kimlik doğrulama: kayıt, giriş, token yenileme, çıkış. Kullanıcı verisi `users` feature'ındadır; auth yalnızca "kim olduğunu doğrulama" işini yapar (`Auth ≠ User`).

## İşlev

- Öğrenci üniversite + öğrenci numarası + şifre ile giriş yapar.
- Kayıt olurken üniversite ve bölüm seçilir; bölüm seçilen üniversiteye ait olmalıdır.
- Access token kısa ömürlüdür (JWT). Refresh token döner (her yenilemede yenisi verilir), veritabanında hash olarak tutulur.
- Eski bir refresh token tekrar kullanılırsa kullanıcının tüm oturumları iptal edilir.
- Çıkışta refresh token iptal edilir.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/auth/register` | Kayıt; token ve kullanıcı döner |
| POST | `/auth/login` | Giriş |
| POST | `/auth/refresh` | Refresh token ile yeni token çifti |
| POST | `/auth/logout` | Refresh token'ı iptal eder |

Kurallar: şifre 8–72 karakter, en az bir harf ve bir rakam. Giriş başarısız denemelerinde zamanlama farkı oluşmaz (sahte karşılaştırma). Auth uçlarında dakikada 20 istek sınırı vardır.

## Mobil (Android, Kotlin / Compose)

- Kod: `features/auth/` (`data/`: API, DTO, repository; `ui/`: ViewModel ve ekranlar).
- DI: Hilt. `UtepApp` `@HiltAndroidApp`, `MainActivity` `@AndroidEntryPoint`; ViewModel'ler `@HiltViewModel`; Retrofit/OkHttp `core/di/NetworkModule.kt` içinde (`@PublicRetrofit` auth ve üniversite, `@AuthedRetrofit` yetkili uçlar).
- `SessionStore`: aktif oturum (`AuthResponse`). Bellekteki değer tek doğruluk kaynağıdır; kalıcılık `SecureSessionStorage` ile: JSON, Android Keystore AES-256-GCM anahtarıyla şifrelenip Jetpack DataStore Preferences'ta tutulur. Açılışta geri yükleme asenkron olur; `restored` bayrağı true olana kadar navigasyon başlamaz.
- Yazmalar `@ApplicationScope` (tek iş parçacıklı) kapsamda sırayla yapılır.
- `AuthInterceptor`: `/auth/` dışındaki her isteğe `Authorization: Bearer <access>` ekler.
- `TokenAuthenticator`: yetkili istek 401 alırsa `/auth/refresh` ile token çiftini yeniler (refresh token döner, eskisi iptal edilir) ve isteği bir kez tekrarlar. Refresh token geçersizse (401) oturum temizlenir ve başlangıç ekranına dönülür. Ağ hatasında oturum korunur.
- `/auth/` uçları yenilemeye girmez: yanlış şifre oturumu silmez.
- Açılışta `GET /users/me` ile oturum sunucuda doğrulanır (`HomeViewModel`).
- Çıkış (`SessionManager.signOut`): yerel oturum hemen temizlenir, sunucuda `/auth/logout` ile refresh token arka planda iptal edilir.
- Giriş ekranı (`LoginScreen`): üniversite seçimi, öğrenci numarası, şifre.
- Kayıt ekranı (`RegisterScreen`): üniversite → fakülte → bölüm seçimi (`GET /universities/{id}` ağacından), ad, soyad, öğrenci numarası, e-posta, şifre. Fakülte yalnızca arayüz seçimidir; backend'e `departmentId` gönderilir.
- Başlangıç ekranı (`StartScreen`) ve geçici ana ekran (`HomeScreen`); yönlendirme `UtepNavHost` ile oturum durumuna göre yapılır.
- İstemci tarafı doğrulama (`AuthValidation`) backend kurallarının aynısıdır; asıl doğrulama backend'dedir.
- Uçtan uca test (yerel backend, fiziksel cihaz): giriş, kayıt, uygulama yeniden açılınca oturumun korunması, access token'ın sunucu tarafında geçersiz kılınıp yenilenmesi (refresh token rotasyonu veritabanında doğrulandı), çıkışta sunucu tarafı iptal.
- Birim testleri (`TokenAuthenticatorTest`): token ekleme, 401'de tek yenileme, refresh reddinde oturum temizleme, auth uçlarında yenilememe.
- Hilt ve DataStore/Keystore geçişinden sonra (2026-12-23) aynı uçtan uca senaryolar yeniden çalıştırıldı: giriş, uygulama yeniden açılınca oturum, çıkış ve sunucuda refresh token iptali. Düz metin token dosyada bulunmadı.

### Bilinen eksikler (mobil)

- Access token süresi (15 dk) dolmadan önce proaktif yenileme yok; yenileme yalnızca 401 geldiğinde yapılıyor.
- Refresh token süresi (30 gün) dolunca kullanıcı tekrar giriş yapar; bu durumda uygulama başlangıç ekranına döner, bilgi mesajı gösterilmez.
- Keystore anahtarı kaybolursa (ör. cihaz sıfırlanırsa) kayıtlı oturum okunamaz; kullanıcı yeniden giriş yapar.
- Eski `EncryptedSharedPreferences` dosyası (`utep_session`) eski sürümlerden kalabilir; kullanılmıyor, zararsız.

## Gereksinim referansları

- §19 Kullanıcı hesabı ve roller
- §22 Öğrenci doğrulama yöntemi (açık, aşağıya bakın)

## Durum

- Backend: tamam
- Mobil: giriş, kayıt, oturum kalıcılığı, token yenileme ve çıkış tamam

## Açık noktalar

- Öğrenci doğrulama yöntemi: kayıt yalnızca üniversite + öğrenci numarası ile yapılıyor. E-posta zorunluluğu kararlaştırıldı: **zorunlu değil**, herhangi bir e-posta kabul ediliyor.
- Şifre sıfırlama (e-posta ile kod): kullanım senaryosu [use-case-05-password-reset.md](../use-cases/use-case-05-password-reset.md). E-posta zorunluluğu ve gönderim servisi kararı bekliyor.
