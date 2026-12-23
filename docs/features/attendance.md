# Attendance

## Kapsam

Katılım kaydı: etkinlik başladığında oluşan yoklama kayıtları, QR ile katılım işaretleme ve yönetici düzeltmeleri.

## İşlev

- Etkinlik başladığında kabul edilmiş her öğrenci için yoklama kaydı oluşur (`NULL`, yani henüz işaretlenmemiş).
- Yönetici etkinlik sırasında dönen bir QR kodu gösterir. Kod 30 saniyede bir yenilenir; önceki pencere de kabul edilir.
- Öğrenci QR kodunu okutur. Kod geçerliyse ve öğrencinin kabul edilmiş başvurusu varsa yoklama `ATTENDED` olur.
- Aynı öğrenci tekrar okutursa hata değil, `alreadyRecorded` bilgisi döner.
- Yönetici yoklamayı düzeltir: `ATTENDED` veya `NOT_ATTENDED`. `NULL → NOT_ATTENDED` geçişi sistem tarafından yapılır (etkinlik bitince).
- Etkinlik bittikten sonra da düzeltme yapılabilir.
- İptal edilen etkinlikte QR ile katılım yapılamaz.

## QR kuralları

- İçerik: `{eventId}.{pencere}.{imza}`. İmza HMAC-SHA256; sunucudaki gizli anahtar istemcide yoktur.
- Yalnızca etkinlik `PUBLISHED` ve devam ederken geçerlidir.
- Bilinen risk: ekran görüntüsü yaklaşık 60 saniye içinde başka bir öğrenci tarafından okutulabilir (kabul edilmiş risk).

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| GET | `/me/attendance` | Öğrencinin yoklama geçmişi |
| GET | `/events/:eventId/attendance` | Yönetici: yoklama listesi |
| GET | `/events/:eventId/attendance-qr` | Yönetici: dönen QR token'ı |
| POST | `/attendance/scan` | Öğrenci: QR tara |
| PATCH | `/attendance/:attendanceId` | Yönetici: düzeltme |

## Mobil

- Android (Kotlin) tarafında henüz yok. Hedef: öğrenci için QR tarama ve yoklama geçmişi; yönetici için dönen QR gösterimi ve yoklama düzeltme (`club-management` içinde).
- Eski Expo ekranları (`ManageEventScreen`, `ScanScreen`) iptal edildi; yeniden yazılacak.

## Gereksinim referansları

- §14 Katılım sistemi, §15 QR kod ile katılım, §20 MVP (katılım geçmişi)

## Durum

- Backend: tamam (geçmiş dahil)
- Mobil (Android): yok

## Açık noktalar

- QR tekrarlı okutma ve ekran görüntüsü riski: pencereyi kısaltmak, konum doğrulaması eklemek veya mevcut hâli kabul etmek kararı henüz netleşmedi. Mevcut karar: 30 saniye pencere.
- Online etkinliklerde QR ile katılımın anlamı tanımlı değil (QR, online etkinlikte de aynı mekanizmayla çalışıyor).
