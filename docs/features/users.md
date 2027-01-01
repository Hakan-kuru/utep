# Users

## Kapsam

Kullanıcı domain'i: kullanıcının kendi bilgileri, sistem rolü ve kullanıcıya bağlı veriler. Kulüp yöneticiliği burada tutulmaz; `ClubMember` üzerinden belirlenir. Kimlik (e-posta, şifre) Firebase'dedir; bu feature yerel profili tutar.

## İşlev

- Giriş yapmış kullanıcının bilgilerini döndürür (ad, soyad, öğrenci numarası, üniversite, bölüm, sistem rolü, e-posta, e-posta doğrulama zamanı).
- Firebase hesabı açıldıktan sonra yerel profili oluşturur (`POST /users/me`).
- Sistem rolü: `USER` veya `ADMIN`. `ADMIN` yalnızca yönetici komutuyla atanır (`scripts/promote-admin.ts`).
- Kullanıcının kendi geçmişi (başvurular, katılım) ilgili feature'ların uçlarında döner; bu feature'da değil.

## Backend

| Method | Yol | Açıklama |
|---|---|---|
| GET | `/users/me` | Giriş yapmış kullanıcı (Firebase Bearer token) |
| POST | `/users/me` | Profil oluşturma (Firebase Bearer token; e-posta token'dan alınır) |

`POST /users/me` gövdesi: `universityId`, `departmentId`, `firstName`, `lastName`, `studentNumber`.
- Bölüm seçilen üniversiteye ait değilse 400.
- Aynı Firebase hesabı veya aynı öğrenci numarası/e-posta zaten kayıtlıysa 409.
- Token geçersizse 401.

Yerel kullanıcı, Firebase `uid`'si ile `User.firebaseUid` alanında eşleşir. Parola bilgisi veritabanında tutulmaz.

## Mobil

- `UsersApi` (`features/users/data/`): `me()` ve `createProfile()`.
- `UserRepository`: `me()`.
- Kayıt akışında profil `AuthRepository.register` içinde oluşturulur (bkz. [auth.md](auth.md)).
- Profil sekmesi (`HomeScreen.kt` içinde): ad, e-posta, öğrenci numarası, doğrulama durumu; "E-postayı doğrula", "Bilgileri yenile", "Çıkış yap".

## Gereksinim referansları

- §3.1 Kullanıcı, §19 Kullanıcı hesabı ve roller

## Durum

- Backend: tamam (`GET /users/me`, `POST /users/me`)
- Mobil (Android): profil okuma ve profil oluşturma tamam; uçtan uca test kısmen (bkz. [auth.md](auth.md))

## Açık noktalar

- Profil ekranında hangi bilgiler düzenlenebilir? Gereksinimde "kullanıcı profilinde tutulacak bilgiler" hâlâ açık (§22).
- Öğrenci numarası ve bölüm değişikliği kuralı tanımlı değil.
