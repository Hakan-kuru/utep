# Events

## Kapsam

Etkinlik domain'i: oluşturma, yayınlama, düzenleme, iptal, silme, listeleme, detay ve etkinlik yaşam döngüsü (başlama, tamamlanma). Başvuru `applications`, yoklama `attendance` feature'ındadır.

## İşlev

- Kulübün aktif yöneticisi etkinlik oluşturur ve yayınlar (tek adım, `PUBLISHED`).
- Etkinlik türü `PHYSICAL` (konum) veya `ONLINE` (bağlantı). Tür sonradan değişmez.
- Başvuru türü `PUBLIC` (kapasiteye göre anında kabul) veya `APPROVAL_REQUIRED` (yönetici onayı).
- Yayınlanmış etkinlik başlamadan önce düzenlenebilir; ad ve tür değiştirilemez. Başvuru açıldıktan sonra başvuru türü ve başvuru başlangıcı değiştirilemez.
- İptal: başlamadan önce yapılır, durum `CANCELLED` olur.
- Silme: yalnızca başvuru başlamadan ve hiç başvuru yokken; silinen etkinliğin kopyası `AuditLog`'a yazılır.
- `onlineLink` yalnızca kabul edilmiş öğrencilere ve kulüp yöneticilerine döner.
- Global admin uygunsuz bir etkinliği iptal edebilir (`AuditLog`'a `EVENT_CANCELLED_BY_ADMIN` yazılır).
- Etkinlik bitiş zamanı geçince zamanlayıcı etkinliği `COMPLETED` yapar (manuel tamamlama endpoint'i yok).
- Etkinlik listesi yalnızca `PUBLISHED` ve `COMPLETED` etkinlikleri döndürür; askıya alınmış kulübün etkinlikleri yalnızca admin ve yöneticiler için görünür.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/clubs/:clubId/events` | Etkinlik oluştur ve yayınla |
| GET | `/events` | Liste (`status`, `clubId`, `upcoming`, `limit`, `offset`) |
| GET | `/events/:eventId` | Detay (kullanıcıya özel başvuru ve yoklama durumu dahil) |
| PATCH | `/events/:eventId` | Düzenleme |
| POST | `/events/:eventId/cancel` | İptal |
| DELETE | `/events/:eventId` | Silme (204) |
| POST | `/admin/events/:eventId/cancel` | Admin iptali |

## Mobil

- Android (Kotlin) tarafında `features/events`: yaklaşan etkinlik listesi ve detay (öğrenci görünümü). Detayda kişisel başvuru ve yoklama durumu gösterilir.
- Henüz yok: etkinliğe başvuru, başvuru geri çekme. Yönetici tarafında etkinlik oluşturma ve yayınlama `club-management` içinde var; düzenleme, iptal ve silme ekranları yok.
- Eski Expo ekranları (`EventListScreen`, `EventDetailScreen`) iptal edildi; yeniden yazılacak.

## Gereksinim referansları

- §11 Etkinlik sistemi, §12 Etkinlik keşfi, §20 MVP

## Durum

- Backend: tamam
- Mobil (Android): liste ve detay (öğrenci); yönetici etkinlik oluşturma ve yayınlama. Başvuru yok.

## Açık noktalar

- Etkinlik kategorisi ve detaylı filtreleme (§12, §22) henüz tanımlı değil; mevcut filtreler yalnızca kulüp, tarih (`upcoming`) ve durum.
- Etkinlik tarihi değişince mevcut başvurular korunuyor (karar). Öğrenciye bildirim MVP dışı.
- Android tarih girişi: metin, `gg.aa.yyyy SS:dd` biçiminde, cihazın saat diliminde. Tarih seçici sonradan eklenebilir.
