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

## Mobil (uygulandı)

- `AuthProvider`: oturum durumu; access token bellekte, refresh token güvenli depoda (`expo-secure-store`).
- Uygulama açılışında oturum otomatik yenilenir.
- Giriş ve kayıt ekranları (`LoginScreen`, `RegisterScreen`), açılış yönlendirmesi (`StartScreen`).

## Gereksinim referansları

- §19 Kullanıcı hesabı ve roller
- §22 Öğrenci doğrulama yöntemi (açık, aşağıya bakın)

## Durum

- Backend: tamam
- Mobil: tamam

## Açık noktalar

- Öğrenci doğrulama yöntemi: kayıt yalnızca üniversite + öğrenci numarası ile yapılıyor. E-posta zorunluluğu kararlaştırıldı: **zorunlu değil**, herhangi bir e-posta kabul ediliyor.
- Şifre sıfırlama akışı tanımlı değil.
