# Clubs

## Kapsam

Kulüp domain'i: onaylanmış kulüpler, üyelik, takip, yönetici rolleri, başkanlık devri. Kulübe ait etkinlikler `events` feature'ındadır; kulüp yönetim ekranları `club-management` ile ortak çalışır.

Kulübün nasıl açıldığı (başvuru ve admin onayı) `club-applications` feature'ındadır: [club-applications.md](club-applications.md). Bir `Club` kaydı yalnızca başvuru onaylandığında oluşur.

## İşlev

- Kulüp listesi ve detayı. Listede yalnızca `APPROVED` kulüpler görünür.
- Askıya alınmış (`SUSPENDED`) kulübün detayını yalnızca admin ve temsilcisi görür.
- Öğrenci kulübü takip eder. Takip resmi üyelik değildir (§9, §23).
- Başkan ve başkan yardımcısı üye ekler, rol atar (başkan yardımcısı yalnızca başkan atayabilir), üye çıkarır.
- Kullanıcı kulüpten ayrılabilir. Başkan doğrudan ayrılamaz; önce başkanlık devretmelidir.
- Başkan ve başkan yardımcısı kulüp bilgisini (ad, açıklama) düzenler.
- **Başkanlık devri:** başkan veya başkan yardımcısı aktif bir üyeyi aday gösterir; admin onaylar. Onayda eski başkan `MANAGER` olur, aday `PRESIDENT` olur.
- Üyelik ve rol geçmişi korunur: değişiklikte eski kayıt kapatılır (`leftAt`), yenisi açılır.

## Kulüp durumları

| Durum | Anlamı |
|---|---|
| `APPROVED` | Aktif kulüp. Listede görünür, etkinlik açabilir. |
| `SUSPENDED` | Admin tarafından askıya alınmış. Etkinlikler gizlenir, yeni başvuru alınmaz. Admin yeniden etkinleştirebilir. |

Bekleyen (`PENDING`) ve reddedilen (`REJECTED`) başvurular kulüp kaydı değildir; `club-applications` feature'ında tutulur.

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
| GET | `/clubs` | Onaylı kulüpler |
| GET | `/clubs/:clubId` | Kulüp detayı (`myRole` dahil) |
| PATCH | `/clubs/:clubId` | Kulüp bilgisi (başkan, başkan yardımcısı) |
| GET | `/me/managed-clubs` | Kullanıcının yönettiği kulüpler ve rolü |
| GET | `/me/follows` | Takip edilen kulüpler |
| POST / DELETE | `/clubs/:clubId/follow` | Takip et / bırak |
| GET | `/clubs/:clubId/members` | Aktif üye listesi (yönetici ve üstü görür) |
| GET | `/clubs/:clubId/member-candidates?q=` | Üniversitedeki aday arama, mevcut rolüyle (yalnızca başkan ve başkan yardımcısı, en az 2 karakter) |
| POST | `/clubs/:clubId/members` | Üye ekle veya rol ata (başkanın rolü değiştirilemez; başkan yardımcısı kendi rolünü değiştiremez) |
| DELETE | `/clubs/:clubId/members/:userId` | Üye çıkar |
| DELETE | `/clubs/:clubId/membership` | Kendi üyeliğinden ayrıl |
| POST | `/clubs/:clubId/presidency-transfers` | Devir talebi oluştur |
| GET | `/clubs/:clubId/presidency-transfers` | Kulübün devir talepleri (yönetici görür) |
| POST | `/presidency-transfers/:id/cancel` | Talebi iptal et |

Kulüp başvurusu (`POST /club-applications`, `GET /me/club-applications`) ve admin uçları (başvuru onayı/reddi, askıya alma, yeniden etkinleştirme, devir onayı) sırasıyla `club-applications` ve `admin` feature'larındadır.

## Mobil

Android (Kotlin) tarafında `features/clubs` altında: kulüp başvuru formu ([club-applications.md](club-applications.md)), "Yönettiğim kulüpler" listesi ve üye yönetim ekranı (üye listesi, aday arama, başkan yardımcısı/yönetici atama, çıkarma). Üye ekranı yetkiye göre düğme gösterir: başkan yardımcısı yalnızca yönetici atayıp çıkarabilir, başkan ikisini de yapabilir. Kulüp keşfi, detay, takip ve ayrılma ekranları henüz yok.

> Eski Expo uygulamasındaki kulüp ekranları iptal edildi; yeni uygulama bunlara bağlı değil.

## Gereksinim referansları

- §4 Kulüp sistemi, §5 Yönetici rolleri, §6 Yetki matrisi, §7 Başkanlık devri, §8 Üyelik geçmişi, §9 Takip, §20 MVP

## Durum

- Backend: tamam
- Mobil: kısmen (başvuru formu, yönetilen kulüpler, üye yönetimi). Keşif, detay, takip, ayrılma, devir ve kulüp bilgisi ekranları yok.

## Açık noktalar

- Karar: başkan yardımcısı başka bir başkan yardımcısı atayamaz; yalnızca başkan atar.
- Karar: başkan yardımcısının kendi rolü değiştirilemez. Rol yalnızca başkanlık devriyle veya kulüp kapatılmasıyla değişir. Başkan yardımcısı yalnızca başkanın çıkarabileceği bir üyedir (§5.1).

- Askıya alınmış kulübün mevcut etkinlikleri gizleniyor ve yeni başvuru alınmıyor (uygulandı). Gereksinim §22'de bu konu açık bırakılmıştı; karar mevcut uygulama olarak kayıt altına alınmalı.
- Kulüp kaydındaki temsilci (`representative`) devirde değişmiyor; bunun yalnızca kayıt amaçlı olması onaylanmalı.
