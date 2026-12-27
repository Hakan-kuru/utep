# Applications

## Kapsam

Öğrencinin etkinliğe başvurusu ve yöneticinin başvuru kararları. Başvuru ile gerçek katılım ayrı kavramlardır (§23); katılım `attendance`'ta tutulur.

## İşlev

- Öğrenci açık başvuru penceresinde, etkinlik başlamadan önce başvurur.
- `PUBLIC` etkinlikte kapasite doluysa başvuru `WAITLISTED`, değilse `ACCEPTED` olur.
- `APPROVAL_REQUIRED` etkinlikte başvuru `PENDING` olur; yönetici karar verir.
- Öğrenci başvurusunu geri çekebilir (`WITHDRAWN`). Geri çekilen başvuru, pencere açıksa yeniden başvurmaya engel değildir.
- Yönetici kabul eder, reddeder (isteğe bağlı sebep) veya bekleme listesine alır.
- Bekleme listesi: yer açılınca en eski bekleyen kabul edilir (kapasite artışında ve kabul edilmiş birinin ayrılmasında).
- Başvuru penceresi bittiğinde `PENDING` kalan başvurular otomatik işlem görmez; yönetici karar verir.
- Başvuru geçmişi korunur; öğrenci tüm başvurularını görebilir.

## Durumlar

`PENDING` → `ACCEPTED` / `REJECTED` / `WAITLISTED` / `WITHDRAWN`; `WAITLISTED` → `ACCEPTED`. Kesin geçişler `business-rules/event-and-application-business-rules.md` içinde.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/events/:eventId/applications` | Başvur |
| GET | `/events/:eventId/application` | Bu etkinlikteki son başvurum |
| POST | `/events/:eventId/application/withdraw` | Geri çek |
| GET | `/me/applications` | Tüm başvurularım (geçmiş dahil) |
| GET | `/events/:eventId/applications` | Yönetici: başvuru listesi |
| POST | `/applications/:id/accept` | Kabul |
| POST | `/applications/:id/reject` | Reddet (isteğe bağlı sebep) |
| POST | `/applications/:id/waitlist` | Bekleme listesine al |

Kapasite kontrolü etkinlik satırının kilitlenmesiyle (`SELECT ... FOR UPDATE`) yapılır.

## Mobil

- Android (Kotlin) `features/applications`: etkinlik detayında başvur ve başvuruyu geri çek; uygunluk kararı `features/events/ui/ApplicationEligibility.kt` içinde (sunucu yine karar verir). Başvuru sonrası etkinlik yeniden okunur.
- Başvurularım listesi (`features/applications/ui/MyApplicationsScreen`): tüm başvurular, geri çekilmiş dahil; etkinliğe gitmek için dokunulur.
- Yönetici başvuru listesi ve kararları (kabul, red, bekleme listesi): etkinlik başvuruları ekranı, `features/applications/ui/ManageEventApplicationsScreen`. Kararlar sunucuda doğrulanır; butonlar yalnızca geçerli geçişleri gösterir.
- Eski Expo ekranları (`EventDetailScreen`, `ManageEventScreen`) iptal edildi; yeniden yazılacak.

## Gereksinim referansları

- §13 Etkinlik başvurusu, §14 Katılım sistemi, §20 MVP (başvuru geçmişi)

## Durum

- Backend: tamam
- Mobil (Android): etkinlik detayında başvur ve geri çek; "Başvurularım" listesi; yönetici kararları (kabul, red, bekleme). Red sebebi girişi henüz yok.

## Açık noktalar

- Başvuru geçmişinin ayrıntı düzeyi (hangi alanlar öğrenciye gösterilecek) belirlenmedi; uygulamada bütün alanlar dönüyor.
- Red sebebi öğrenciye gösterilip gösterilmeyeceği mobil ekranda henüz karara bağlanmadı.
