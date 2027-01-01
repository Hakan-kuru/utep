# Auth

## Kapsam

Kimlik doğrulama: kayıt, giriş, şifre sıfırlama, e-posta doğrulama, çıkış. Kimlik işlemleri **Firebase Authentication** ile yapılır; uygulama kendi parolasını, JWT'sini veya refresh token'ını tutmaz. Kullanıcı verisi (ad, soyad, öğrenci numarası, üniversite, bölüm, rol) `users` feature'ında, PostgreSQL'de tutulur (`Auth ≠ User`).

## Mimari

- **Firebase Authentication:** e-posta/şifre, şifre sıfırlama bağlantısı, doğrulama bağlantısı, ID token üretimi.
- **NestJS backend:** Firebase ID token'ını Admin SDK ile doğrular (`verifyIdToken`, iptal kontrolü açık). Token'ın `uid`'si ile yerel `User` kaydı eşleştirilir (`User.firebaseUid`).
- **PostgreSQL:** üniversite, fakülte, bölüm, kullanıcı profili ve domain verisi.

Akış: istemci Firebase'e giriş yapar → aldığı ID token'ı her istekte `Authorization: Bearer <token>` ile backend'e gönderir → backend token'ı doğrular ve yerel kullanıcıyı bulur.

## İşlev

- Giriş: e-posta ve şifre (Firebase).
- Kayıt: önce Firebase hesabı açılır, ardından `POST /users/me` ile profil (üniversite, bölüm, ad, soyad, öğrenci numarası) oluşturulur. Profil oluşturulamazsa Firebase hesabı silinir; profili olmayan yarım hesap kalmaz.
- Bölüm seçilen üniversiteye ait olmalıdır (backend 400 döner).
- Şifre sıfırlama: Firebase, kayıtlı adrese sıfırlama **bağlantısı** gönderir. Kod yoktur.
- E-posta doğrulama: Firebase doğrulama **bağlantısı** gönderir. Kullanıcı bağlantıya tıkladıktan sonra uygulama durumu yeniler (`refreshVerification`). Doğrulama isteğe bağlıdır; doğrulanmamış hesap kullanılabilir.
- Çıkış: Firebase oturumu kapatılır, yerel oturum temizlenir.
- Brute-force koruması ve hesap kilidi Firebase tarafından yönetilir.

## Backend

Auth için ayrı bir uç yoktur. Korumalı uçlar `FirebaseAuthGuard` ile korunur.

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/users/me` | Firebase hesabı için yerel profil oluşturur (Bearer: Firebase ID token). 201; bölüm uyuşmazlığı 400; zaten profil varsa 409 |
| GET | `/users/me` | Giriş yapmış kullanıcı (Bearer: Firebase ID token) |

Guard'lar:
- `FirebaseAuthGuard`: token doğrulanır, yerel kullanıcı bulunur. Yoksa 401.
- `FirebaseTokenGuard`: yalnızca token doğrulanır (profil oluşturma için; yerel kullanıcı henüz yok).
- `OptionalFirebaseGuard`: token varsa kullanıcıyı ekler, yoksa anonim devam eder.

Eşleşme kuralı: token'ın `uid`'sine bağlı kullanıcı yoksa ve Firebase `email_verified` true ise, aynı e-postalı bağlı olmayan yerel kullanıcıya `firebaseUid` bağlanır (ilk doğrulanmış girişte).

## Mobil (Android, Kotlin / Compose)

- Kimlik: `core/auth/FirebaseAuthGateway` arayüzü ve `FirebaseAuthClient` uygulaması (Firebase Auth çağrılarını sarmalar; testte sahtesi kullanılır).
- `AuthInterceptor`: her isteğe güncel Firebase ID token'ını `Authorization: Bearer` olarak ekler. Token yenileme Firebase SDK'da otomatik yapılır; ayrı bir `TokenAuthenticator` yoktur.
- `SessionStore`: yalnızca bellekte, aktif `UserDto`. Kalıcılık yoktur; uygulama açılışında Firebase oturumu varsa `GET /users/me` ile yüklenir (`SessionManager.restore`).
- `SessionManager`: `restore`, `loadProfile` (401 → Firebase oturumu kapatılır), `adopt`, `signOut`.
- `AuthRepository`: `signIn`, `register` (kayıt + profil, hata durumunda geri alma), `sendPasswordReset`, `sendVerificationEmail`, `refreshVerification`. Firebase hata kodları `AuthError` türüne çevrilir.
- Ekranlar: `LoginScreen` (e-posta, şifre; "Şifremi unuttum" ve "Kayıt ol"), `RegisterScreen` (üniversite → fakülte → bölüm, ad, soyad, öğrenci numarası, e-posta, şifre), `ForgotPasswordScreen` (bağlantı gönderir), `EmailVerificationScreen` (bağlantı gönder / "kontrol et").
- DI: Hilt. Firebase Auth bağlamaları `core/di/FirebaseModule.kt` içinde.

### Test durumu

- Birim testleri (`AuthRepositoryTest`, `LoginViewModelTest`): 81/81 geçiyor (`:app:testDebugUnitTest`).
- Uçtan uca (yerel backend, Firebase projesi `utep-6a172`, fiziksel cihaz): Firebase kayıt + profil oluşturma (201), `GET /users/me` (200), geçersiz token (401) doğrulandı. Telefonda giriş yapıldı ve profil ekranı backend verisini gösterdi.
- Telefonda henüz denenmedi: yeni kayıt akışı, doğrulama bağlantısı, şifre sıfırlama bağlantısı.

## Gereksinim referansları

- §19 Kullanıcı hesabı ve roller
- §22 Öğrenci doğrulama yöntemi

## Durum

- Backend: Firebase ID token doğrulama ve profil uçları tamam (e2e 99/99).
- Mobil: giriş, kayıt, oturum yükleme, çıkış, şifre sıfırlama ve doğrulama ekranları derleniyor; cihaz üstü test kısmen tamam.

## Açık noktalar

- Öğrenci doğrulama: kayıt yalnızca üniversite + öğrenci numarası ile profil alır; e-posta doğrulama isteğe bağlı. Doğrulamanın zorunlu olup olmayacağı karar bekliyor.
- Firebase tarafında e-posta şablonları (Türkçe metin, gönderen adı) henüz düzenlenmedi.
- Mevcut Firebase test hesapları (`utep-check-…@example.com`) silinmedi; geliştirme sonunda temizlenmeli.
