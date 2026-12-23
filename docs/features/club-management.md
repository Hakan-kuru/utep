# Club Management (mobil)

## Kapsam

Mobil uygulamanın kulüp yöneticisi alanı. Backend'de bu adında bir modül yoktur: yönetici işlemleri `clubs`, `events`, `applications` ve `attendance` modüllerindeki uçları kullanır. Bu feature yalnızca ekran akışlarını bir araya getirir ve yönetici rolünü olan kullanıcıya açılır.

## İşlev

- Yönetilen kulüpleri listeler (rol ile birlikte).
- Kulübün etkinliklerini listeler; yeni etkinlik oluşturur.
- Etkinlik yönetimi: başvuruları kabul, bekleme, red; yoklamayı düzeltme; dönen QR kodu göstermek.
- Planlanan: etkinlik düzenleme ve iptal; kulüp bilgisi düzenleme; başkanlık devri talebi; üye ekleme ve çıkarma.

## Ekranlar

| Ekran | Rota | Kullandığı API |
|---|---|---|
| `ManagedClubsScreen` | `/manage` | `GET /me/managed-clubs` |
| `ClubEventsScreen` | `/manage/:clubId` | `GET /events?clubId=` |
| `NewEventScreen` | `/manage/:clubId/new` | `POST /clubs/:clubId/events` |
| `ManageEventScreen` | `/manage/event/:eventId` | başvuru, yoklama ve QR uçları |

Etkinlik listesinin üst çubuğundaki "Yönetim" bağlantısından ulaşılır.

## Mobil dosya yapısı

- `api.ts`: `managedClubs`, `createEvent`. Diğer çağrılar ilgili feature API'lerinden gelir (`events`, `applications`, `attendance`).
- `types.ts`: `ManagedClub`.

## Gereksinim referansları

- §5 Yönetici rolleri, §11 Etkinlik oluşturma, §13 Başvuru yönetimi, §14 Katılım

## Durum

- Mobil: liste, etkinlik oluşturma, başvuru ve yoklama yönetimi, QR tamam
- Eksik: etkinlik düzenleme ve iptal, kulüp bilgisi, devir talebi, üye yönetimi

## Açık noktalar

- Kulüp yöneticisi ekranlarının yalnızca rolü olan kullanıcıya görünmesi (şu an her giriş yapmış kullanıcı açabiliyor; uç yetkisi backend'de zaten kontrol ediliyor).
