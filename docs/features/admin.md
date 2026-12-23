# Admin

## Kapsam

Global sistem yöneticisinin (`ADMIN` sistem rolü) platform üzerindeki yetkileri. Normal kulüp ve etkinlik süreçlerinin parçası değildir (§18).

## İşlev

- Kulüp başvurularını listeler, onaylar, reddeder ve onaylı kulübü askıya alır.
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
| GET | `/admin/clubs` | Kulüp listesi (durum filtresi) |
| POST | `/admin/clubs/:id/approve` | Kulübü onayla (temsilci başkan olur) |
| POST | `/admin/clubs/:id/reject` | Kulübü reddet |
| POST | `/admin/clubs/:id/suspend` | Kulübü askıya al |
| GET | `/admin/presidency-transfers` | Bekleyen devir talepleri |
| POST | `/admin/presidency-transfers/:id/approve` | Devri onayla |
| POST | `/admin/presidency-transfers/:id/reject` | Devri reddet |
| POST | `/admin/events/:id/cancel` | Etkinliği iptal et |
| POST | `/admin/clubs/:id/members` | Üye ekle / rol ata (başkan hariç) |
| DELETE | `/admin/clubs/:id/members/:userId` | Üye çıkar (başkan hariç) |

Yetki: `JwtAuthGuard` + `RolesGuard` + `@Roles(ADMIN)`. Admin atamak için yalnızca komut satırı betiği var (`npm run admin:promote -- <email>`).

## Mobil

Henüz yok. Hedef: `features/admin`. Öncelik: kulüp onayı ve devir onayı.

## Gereksinim referansları

- §18 Global sistem yöneticisi, §7 Başkanlık devri, §4.1 Kulüp oluşturma

## Durum

- Backend: tamam
- Mobil: yok

## Açık noktalar

- Admin işlemleri için denetim kaydı yalnızca etkinlik iptali ve silme için yazılıyor. Kulüp onayı, askı ve devir kararlarının da denetim kaydına yazılıp yazılmayacağı netleşmedi.
- Admin'in yaptığı üniversite oluşturma için mobil ekran yok; veri şimdilik API veya betikle giriliyor.
