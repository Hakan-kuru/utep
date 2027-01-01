# Club Management (mobil)

## Kapsam

Mobil uygulamanın kulüp yöneticisi alanı. Backend'de bu adında bir modül yoktur: yönetici işlemleri `clubs`, `events`, `applications` ve `attendance` modüllerindeki uçları kullanır. Bu feature yalnızca ekran akışlarını bir araya getirir ve yönetici rolünü olan kullanıcıya açılır.

## İşlev

- Yönetilen kulüpleri listeler (rol ile birlikte).
- Kulübün etkinliklerini listeler; yeni etkinlik oluşturur.
- Etkinlik yönetimi: başvuruları kabul, bekleme, red; yoklamayı düzeltme; dönen QR kodu göstermek.
- Etkinlik iptali ve silme UC02 kurallarına göre uygulanır (bkz. docs/api-endpoints/UC02-creating-and-managing-an-event.md).
- Planlanan: devir onayı için admin ekranı (admin.md).

## Planlanan ekranlar

Eski Expo uygulamasındaki ekranlar iptal edildi. Aşağıdaki liste Android'de yeniden yazılacak ekranların hedefidir; rotalar Compose navigasyonuna göre yeniden tanımlanacak.

| Ekran | Rota | Kullandığı API |
|---|---|---|
| `ManagedClubsScreen` | `/manage` | `GET /me/managed-clubs` |
| `ClubEventsScreen` | `/manage/:clubId` | `GET /events?clubId=` |
| `NewEventScreen` | `/manage/:clubId/new` | `POST /clubs/:clubId/events` |
| `ManageEventScreen` | `/manage/event/:eventId` | başvuru, yoklama ve QR uçları |

Etkinlik listesinin üst çubuğundaki "Yönetim" bağlantısından ulaşılır.

## Mobil yapı (Android)

Şu an yalnızca `features/events/ui` içindeki etkinlik ekranları (`ClubEventsScreen`, `NewEventScreen`) ve `features/clubs/ui` içindeki yönetilen kulüp ekranı var. Ayrı `features/club-management/` paketi henüz açılmadı. Bu feature kendi API çağrılarını tutmaz; `clubs`, `events`, `applications` ve `attendance` feature'larının repository'lerini kullanır.

## Gereksinim referansları

- §5 Yönetici rolleri, §11 Etkinlik oluşturma, §13 Başvuru yönetimi, §14 Katılım

## Durum

- Mobil (Android): yönetilen kulüpler, üye yönetimi, etkinlik oluşturma/yayınlama, başvuru yönetimi, yoklama ve dönen QR, etkinlik iptali ve silme (UC02 kuralları, istemcide gizleme; sunucu ayrıca kontrol eder) tamam.
- Etkinlik düzenleme (`PATCH /events/:id`): açıklama, konum (fiziksel), çevrim içi bağlantı (online), kontenjan, dört tarih ve başvuru türü. Başlamamış ve yayınlanmış etkinlikte açık; kontenjan başvuru başladıktan sonra yalnızca artırılabilir. Tarihler ve başvuru türü de düzenlenebilir; her biri UC02'deki kilit kurallarına göre (başvuru başladıktan sonra başvuru başlangıcı ve türü kilitlenir). Yalnızca değişen tarihler gönderilir.
- Kulüp bilgisi düzenleme (`PATCH /clubs/:id`): ad ve açıklama; yalnızca başkan ve başkan yardımcısı, kulüp onaylı olmalı. Yönetilen kulüpler ekranındaki "Bilgileri düzenle".
- Başkanlık devri (`presidency-transfers`): başkan ve başkan yardımcısı aday seçip talep eder; talep eden ya da başkan bekleyen talebi iptal eder. Talebin onayı/reddi admin tarafındadır ve Android admin ekranında henüz yok (bkz. admin.md).

## Açık noktalar

- Kulüp yöneticisi ekranlarının yalnızca rolü olan kullanıcıya görünmesi (şu an her giriş yapmış kullanıcı açabiliyor; uç yetkisi backend'de zaten kontrol ediliyor).
