# Club Applications

## Kapsam

Kulüp açma süreci: bir kullanıcının kulüp başvurusu yapması, global yöneticinin başvuruyu onaylaması veya reddetmesi. Kulüp kaydı yalnızca onayda oluşur; başvuru ile kulüp ayrı kayıtlardır.

Onaylanan kulübün yönetimi `clubs` feature'ındadır ([clubs.md](clubs.md)).

## Neden ayrı kayıt?

Başvuru ve kulüp farklı yaşam döngülerine sahiptir:

- Başvuru bekleyebilir, reddedilebilir; bu durumda gerçek bir kulüp açılmamalıdır.
- Kulüp, onay anında başvurudaki bilgilerle açılır ve başvuranı başkan yapar.

Bu nedenle bekleyen ve reddedilen başvurular `clubs` tablosunda tutulmaz; `ClubApplication` tablosunda tutulur. `Club.status` yalnızca `APPROVED` veya `SUSPENDED` olabilir.

## Akış

1. Kullanıcı kulüp adı (2–120 karakter) ve isteğe bağlı açıklama (en fazla 2000 karakter) ile `POST /club-applications` çağırır.
   - Başvuru `PENDING` olarak kaydedilir. `clubId` boştur. Kulüp henüz yoktur.
   - Temsilci: `representativeId` gönderilmezse başvuruyu yapan kişi olur. Gönderilirse aynı üniversiteden olmalıdır.
   - Üniversite, başvuranın kayıtlı üniversitesinden alınır; istekte gönderilmez.
2. Admin bekleyen başvuruları `GET /admin/club-applications?status=PENDING` ile listeler.
3. **Onay** (`POST /admin/club-applications/:id/approve`), tek transaction içinde:
   - Başvurunun durumu `APPROVED` olur ve `reviewedAt` yazılır (koşullu güncelleme; aynı başvuru iki kez onaylanamaz).
   - Başvurudaki ad, açıklama ve üniversite ile yeni bir `Club` kaydı açılır, `status` `APPROVED`, `representativeId` temsilci olur.
   - Temsilci bu kulübe `PRESIDENT` üyeliği ile eklenir.
   - Başvuru yeni kulübe bağlanır (`clubId`).
4. **Red** (`POST /admin/club-applications/:id/reject`): başvurunun durumu `REJECTED` olur. Kulüp açılmaz.
5. Onaylanmış veya reddedilmiş başvuru tekrar onaylanamaz veya reddedilemez (409).

Askıya alınmış kulüp `clubs` feature'ında yönetilir (`suspend` / `reactivate`); yeniden etkinleştirme yeni kulüp açmaz.

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| POST | `/club-applications` | Kulüp başvurusu (`PENDING`) |
| GET | `/me/club-applications` | Kendi başvuruları (başvuran veya temsilci olarak) |
| GET | `/admin/club-applications` | Başvuru listesi (`?status=`), yalnızca ADMIN |
| POST | `/admin/club-applications/:id/approve` | Onayla, kulübü aç, başvuranı başkan yap |
| POST | `/admin/club-applications/:id/reject` | Reddet |

Yanıt alanları: `id`, `name`, `description`, `status`, `universityId`, `applicantId`, `representativeId`, `clubId` (yalnızca onaydan sonra), `createdAt`, `reviewedAt`.

Veri: Prisma modeli `ClubApplication`, enum `ClubApplicationStatus` (`PENDING`, `APPROVED`, `REJECTED`). Migration: `20261224120000_club_applications`; bu migration'dan önceki bekleyen ve reddedilmiş `Club` kayıtlarını test verisi olarak siler.

## Mobil (Android)

- Başvuru formu: `features/clubs` (`ClubApplicationScreen`). Ad ve açıklama alınır; temsilci olarak başvuran kişi gönderilir.
- Admin onay listesi: `features/admin` (`AdminClubApprovalsScreen`), yalnızca ADMIN rolündeki kullanıcıya görünür.
- Henüz yok: kullanıcının kendi başvurularını ve durumlarını görebileceği ekran; temsilci seçimi.

## Gereksinim referansları

- §4.1 Kulüp oluşturma, §4.2 Kulüp temsilcisi, §5 Yönetici rolleri

## Durum

- Backend: tamam
- Mobil: başvuru formu ve admin onay listesi tamam; kullanıcının başvuru durumu ekranı yok

## Açık noktalar

- Temsilci seçimi: gereksinim §4.1, başvuru sırasında bir temsilcinin belirtilmesini istiyor. Backend `representativeId` alanını destekliyor, ancak Android formunda seçim yok (aday listesi için kullanıcı arama ucu gerekiyor).
- Başvuru reddinde sebep alınıp alınmayacağı ve başvuranın kendi bekleyen başvurusunu geri çekip çekemeyeceği netleşmedi.
- Kulüp adının benzersizliği tanımlı değil; aynı isimde birden fazla kulüp açılabilir.

## Karar notları

- Reddedilen başvuru yeniden gönderilebilir. Yeni bir `PENDING` başvuru açılır; eskisi `REJECTED` olarak kalır.
- Admin, başvuru olmadan doğrudan kulüp açabilir: `POST /admin/clubs` (`name`, isteğe bağlı `description`, `presidentId`). Kulüp hemen `APPROVED` olur ve `presidentId` kullanıcısı başkan olur.
