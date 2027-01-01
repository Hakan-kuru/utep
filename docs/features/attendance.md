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

## Mobil (Android)

- Kod: `features/attendance/` (`data/`: API, DTO, repository; `ui/`: ekranlar ve ViewModel'ler). QR yardımcıları `core/qr/QrCode.kt`.
- Öğrenci (`MyAttendanceScreen`, Profil sekmesindeki "Yoklamalarım"): yoklama geçmişi ve "QR tara". Tarama Google kod tarayıcısıyla yapılır (`play-services-code-scanner`); kamera izni istenmez. Okutulan metin `POST /attendance/scan` ile gönderilir ve sonuç mesajı gösterilir.
- Yönetici (`ManageEventAttendanceScreen`, Başvurular ekranındaki "Yoklama"): dönen QR (`GET /events/:id/attendance-qr`) 15 saniyede bir yenilenir ve ZXing ile çizilir; yoklama listesinde "Katıldı" / "Katılmadı" düzeltmesi (`PATCH /attendance/:id`).
- Eski Expo ekranları iptal edildi.

### Test durumu

- Birim testleri (`AttendanceRepositoryTest`): scan isteği ve token, 400/409 hata eşlemesi, yönetici listesi.
- Telefonda QR okutma ve dönen QR henüz denenmedi (sona bırakıldı). İlk taramada Google kod tarayıcı modülü indirilebilir.

## Gereksinim referansları

- §14 Katılım sistemi, §15 QR kod ile katılım, §20 MVP (katılım geçmişi)

## Durum

- Backend: tamam (geçmiş dahil)
- Mobil (Android): kodu yazıldı ve derleniyor; cihaz üstü test bekliyor

## Açık noktalar

- QR tekrarlı okutma ve ekran görüntüsü riski: pencereyi kısaltmak, konum doğrulaması eklemek veya mevcut hâli kabul etmek kararı henüz netleşmedi. Mevcut karar: 30 saniye pencere.
- Online etkinliklerde QR ile katılımın anlamı tanımlı değil (QR, online etkinlikte de aynı mekanizmayla çalışıyor).
