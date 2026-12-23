# Users

## Kapsam

Kullanıcı domain'i: kullanıcının kendi bilgileri, sistem rolü ve kullanıcıya bağlı veriler. Kulüp yöneticiliği burada tutulmaz; `ClubMember` üzerinden belirlenir.

## İşlev

- Giriş yapmış kullanıcının bilgilerini döndürür (ad, soyad, öğrenci numarası, üniversite, bölüm, sistem rolü).
- Sistem rolü: `STUDENT` veya `ADMIN`. `ADMIN` yalnızca yönetici komutuyla atanır (`scripts/promote-admin.ts`).
- Kullanıcının kendi geçmişi (başvurular, katılım) ilgili feature'ların uçlarında döner; bu feature'da değil.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| GET | `/users/me` | Giriş yapmış kullanıcı |

Parola hash'i hiçbir yanıtta dönmez.

## Mobil

- Android (Kotlin) tarafında `GET /users/me` henüz çağrılmıyor. Giriş ve kayıt yanıtındaki `user` alanı kullanılıyor (`SessionStore`).
- Profil ekranı yok (aşağıdaki açık nokta).

## Gereksinim referansları

- §3.1 Kullanıcı, §19 Kullanıcı hesabı ve roller

## Durum

- Backend: tamam (tek uç)
- Mobil (Android): kısmen (giriş yanıtındaki kullanıcı verisi kullanılıyor, profil ekranı yok)

## Açık noktalar

- Profil ekranında hangi bilgiler düzenlenebilir? Gereksinimde "kullanıcı profilinde tutulacak bilgiler" hâlâ açık (§22).
- Öğrenci numarası ve bölüm değişikliği kuralı tanımlı değil.
