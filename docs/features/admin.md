# Admin

## Kapsam

Global sistem yöneticisinin (`ADMIN` sistem rolü) platform üzerindeki yetkileri. Normal kulüp ve etkinlik süreçlerinin parçası değildir (§18).

## İşlev

- Kulüp başvurularını listeler, onaylar veya reddeder. Onay kulübü açar ve başvuranı başkan yapar ([club-applications.md](club-applications.md)).
- Onaylı kulübü askıya alır ve askıdaki kulübü yeniden etkinleştirir.
- Başkanlık devir taleplerini onaylar veya reddeder (§7).
- Herhangi bir kulübün yetkililerini yönetir: yönetici ve başkan yardımcısı atar, üye çıkarır. Başkanı doğrudan kaldıramaz ve başkanlık atayamaz; bu yalnızca devir akışıyla olur.
- Uygunsuz bir etkinliği iptal eder; işlem denetim kaydına yazılır.
- Üniversite, fakülte ve bölüm verisini oluşturur.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/admin/universities` | Üniversite oluştur |
| POST | `/admin/universities/:id/faculties` | Fakülte oluştur |
| POST | `/admin/faculties/:id/departments` | Bölüm oluştur |
| GET | `/admin/club-applications` | Kulüp başvuruları (`?status=PENDING\|APPROVED\|REJECTED`) |
| POST | `/admin/clubs` | Kulübü doğrudan aç; `presidentId` kullanıcısı başkan olur |
| POST | `/admin/club-applications/:id/approve` | Başvuruyu onayla: kulüp açılır, başvuran `PRESIDENT` olur |
| POST | `/admin/club-applications/:id/reject` | Başvuruyu reddet (kulüp açılmaz) |
| GET | `/admin/clubs` | Kulüp listesi (`?status=APPROVED\|SUSPENDED`) |
| POST | `/admin/clubs/:id/suspend` | Onaylı kulübü askıya al |
| POST | `/admin/clubs/:id/reactivate` | Askıdaki kulübü yeniden etkinleştir (yeni kulüp açmaz) |
| GET | `/admin/presidency-transfers` | Bekleyen devir talepleri |
| POST | `/admin/presidency-transfers/:id/approve` | Devri onayla |
| POST | `/admin/presidency-transfers/:id/reject` | Devri reddet |
| POST | `/admin/events/:id/cancel` | Etkinliği iptal et |
| POST | `/admin/clubs/:id/members` | Üye ekle / rol ata (başkan hariç) |
| DELETE | `/admin/clubs/:id/members/:userId` | Üye çıkar (başkan hariç) |

Yetki: `JwtAuthGuard` + `RolesGuard` + `@Roles(ADMIN)`. Admin atamak için yalnızca komut satırı betiği var (`npm run admin:promote -- <email>`).

## Mobil (Android)

- Kulüp başvuru onayı: `features/admin` altında bekleyen başvuruların listesi, onayla ve reddet. Yalnızca `ADMIN` rolündeki kullanıcının ana ekranında görünür.
- Mobilde devir onayı/reddi var ("Başkanlık devirleri", yönetim paneli).
- Henüz yok: askıya alma / yeniden etkinleştirme, admin üye atama, admin etkinlik iptali ve üniversite/fakülte/bölüm yönetimi.

## Gereksinim referansları

- §18 Global sistem yöneticisi, §7 Başkanlık devri, §4.1 Kulüp oluşturma

## Durum

- Backend: tamam
- Mobil: kulüp başvuru onayı tamam; diğer admin işlemleri yok

## Açık noktalar

- Admin işlemleri için denetim kaydı yalnızca etkinlik iptali ve silme için yazılıyor. Kulüp başvurusu onayı/reddi, askı ve devir kararlarının da denetim kaydına yazılıp yazılmayacağı netleşmedi.
- Admin'in yaptığı üniversite oluşturma için mobil ekran yok; veri şimdilik API veya betikle giriliyor.
- Admin'in doğrudan kulüp oluşturup yönetici atayabilmesi ve kullanıcı arama ucu kararı bekliyor.
