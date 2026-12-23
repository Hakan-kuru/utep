# Universities

## Kapsam

Üniversite, fakülte ve bölüm verisi. Sistem birden fazla üniversiteyi destekleyecek şekilde tasarlandı; her kullanıcı, kulüp ve etkinlik bir üniversiteye bağlıdır.

## İşlev

- Giriş ve kayıt ekranlarında üniversite seçimi için listeyi verir.
- Kayıtta bölüm seçimi için bir üniversitenin fakülte ve bölüm ağacını verir.
- Üniversite, fakülte ve bölüm oluşturma yalnızca admin tarafından yapılır (admin feature'ında).

## Backend (uygulandı)

| Method | Yol | Açıklama |
|---|---|---|
| GET | `/universities` | Üniversite listesi (id, ad) |
| GET | `/universities/:universityId` | Üniversite + fakülteler + bölümler |

Oluşturma uçları `admin` feature'ında: `POST /admin/universities`, `POST /admin/universities/:id/faculties`, `POST /admin/faculties/:id/departments`.

Kurallar: öğrenci numarası üniversite içinde benzersizdir (`University + studentNumber`). Aynı numara farklı üniversitelerde olabilir.

## Mobil

- Android: `features/universities/data` (`UniversityApi`, `UniversityRepository`). `list()` giriş ve kayıt ekranlarında üniversite seçiciyi, `tree()` kayıt ekranında fakülte ve bölüm seçicileri besler.

## Gereksinim referansları

- §2 Temel problemler (üniversite bazlı yapı), §18 Global yönetici (akademik yapı)

## Durum

- Backend: tamam
- Mobil (Android): tamam (yalnızca okuma)

## Açık noktalar

- Üniversite yönetimi için admin ekranı yok; şu an veri yalnızca API ile girilir.
