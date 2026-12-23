# Clubs

## Kapsam

Kulüp domain'i: kulüp kaydı ve onayı, üyelik, takip, yönetici rolleri, başkanlık devri. Kulübe ait etkinlikler `events` feature'ındadır; kulüp yönetim ekranları `club-management` ile ortak çalışır.

## İşlev

- Öğrenci kulüp kurmak için başvurur (`PENDING`). Onay admin tarafından verilir.
- Kulüp listesi ve detayı; kulüp `APPROVED` değilse yalnızca admin ve temsilci görür.
- Öğrenci kulübü takip eder. Takip resmi üyelik değildir (§9, §23).
- Başkan ve başkan yardımcısı üye ekler, rol atar (başkan yardımcısı yalnızca başkan atayabilir), üye çıkarır.
- Kullanıcı kulüpten ayrılabilir. Başkan doğrudan ayrılamaz; önce başkanlık devretmelidir.
- Başkan ve başkan yardımcısı kulüp bilgisini (ad, açıklama) düzenler.
- **Başkanlık devri:** başkan veya başkan yardımcısı aktif bir üyeyi aday gösterir; admin onaylar. Onayda eski başkan `MANAGER` olur, aday `PRESIDENT` olur.
- Üyelik ve rol geçmişi korunur: değişiklikte eski kayıt kapatılır (`leftAt`), yenisi açılır.

## Roller ve yetkiler

| Rol | Yapabilecekleri |
|---|---|
| Başkan (`PRESIDENT`) | Kulüp bilgisi, üye ekleme/çıkarma, başkan yardımcısı atama, devir talebi |
| Başkan yardımcısı (`VICE_PRESIDENT`) | Kulüp bilgisi, yönetici ekleme/çıkarma, devir talebi |
| Yönetici (`MANAGER`) | Etkinlik yönetimi (`events`, `applications`, `attendance` üzerinden) |
| Üye | Takip, ayrılma |

Bir kullanıcı sınırsız sayıda kulüpte yönetici olabilir (karar: sınır yok).

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/clubs` | Kulüp başvurusu (PENDING) |
| GET | `/clubs` | Onaylı kulüpler |
| GET | `/clubs/:clubId` | Kulüp detayı |
| PATCH | `/clubs/:clubId` | Kulüp bilgisi (başkan, başkan yardımcısı) |
| GET | `/me/managed-clubs` | Kullanıcının yönettiği kulüpler ve rolü |
| GET | `/me/follows` | Takip edilen kulüpler |
| POST / DELETE | `/clubs/:clubId/follow` | Takip et / bırak |
| POST | `/clubs/:clubId/members` | Üye ekle veya rol ata |
| DELETE | `/clubs/:clubId/members/:userId` | Üye çıkar |
| DELETE | `/clubs/:clubId/membership` | Kendi üyeliğinden ayrıl |
| POST | `/clubs/:clubId/presidency-transfers` | Devir talebi oluştur |
| GET | `/clubs/:clubId/presidency-transfers` | Kulübün devir talepleri (yönetici görür) |
| POST | `/presidency-transfers/:id/cancel` | Talebi iptal et |

Admin uçları (onay, askı, devir onayı) `admin` feature'ında.

## Mobil

Android (Kotlin) tarafında henüz yok. Hedef: `features/clubs` (keşif, detay, takip, başvuru, ayrılma). Yönetici tarafındaki kulüp ekranları `club-management` içinde.

> Eski Expo uygulamasındaki kulüp ekranları iptal edildi; yeni uygulama bunlara bağlı değil.

## Gereksinim referansları

- §4 Kulüp sistemi, §5 Yönetici rolleri, §6 Yetki matrisi, §7 Başkanlık devri, §8 Üyelik geçmişi, §9 Takip, §20 MVP

## Durum

- Backend: tamam
- Mobil: yok (keşif, takip, başvuru, ayrılma, devir, kulüp bilgisi)

## Açık noktalar

- Askıya alınmış kulübün mevcut etkinlikleri gizleniyor ve yeni başvuru alınmıyor (uygulandı). Gereksinim §22'de bu konu açık bırakılmıştı; karar mevcut uygulama olarak kayıt altına alınmalı.
- Kulüp kaydındaki temsilci (`representative`) devirde değişmiyor; bunun yalnızca kayıt amaçlı olması onaylanmalı.
