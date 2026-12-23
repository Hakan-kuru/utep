# Haftalık Çalışma Özeti — Hafta 2 ve Hafta 3

Bu dosya [ilk haftanın özetinden](./first-week.md) sonra yapılanları kaydeder. Backend işleri ikinci haftaya, mobil işler üçüncü haftaya ayrılmıştır.

> Tarih notu: Git commit'leri ve migration tarihleri esas alınmıştır. Backend kodunun büyük kısmı 23 Aralık 2026'da ilk commit olarak kaydedildi; bu yüzden kodun yazıldığı dönem ile commit tarihi farklı olabilir.

---

## Hafta 2 — Backend (16–20 Aralık 2026)

**Dönem:** 16–20 Aralık 2026 (kod commit'i: 23 Aralık 2026)

### Bu Hafta Yapılanlar

#### 1. Dokümanların Güncellenmesi

* UC-03 (başvuru yönetimi) use case'i güncellendi.
* İş kuralları ve domain model yeniden gözden geçirildi.
* API endpoint dokümanları güncellendi.
* Her backend modülü için feature dokümanları yazıldı (`docs/features/`).

Commit'ler: `4b675c7`, `8997e69` (16 Aralık), `aed1061` (20 Aralık).

[API endpoint'leri](../docs/api-endpoints) · [iş kuralları](../docs/business-rules/event-and-application-business-rules.md) · [feature dokümanları](../docs/features/README.md)

#### 2. Veritabanı Migration'ları

Prisma şeması ilk hafta kuruldu (28 Eylül'de `init` ve `update_club_member_lifecycle`). Bu hafta aşağıdaki migration'lar eklendi:

| Migration | Tarih | Amaç |
|---|---|---|
| `club_status_and_follow` | 16 Aralık | Kulüp durumu (onay/askı) ve kulüp takibi |
| `add_refresh_token` | 16 Aralık | Refresh token tablosu (hash olarak saklanır, rotasyon) |
| `add_user_password_hash` | 16 Aralık | Kullanıcı şifre özeti |
| `add_audit_log` | 16 Aralık | Yönetici ve kritik işlemler için denetim kaydı |
| `add_presidency_transfer` | 19 Aralık | Kulüp başkanlığı devir talebi |

Migration'lar yerel PostgreSQL (Docker, `utep-postgres`) üzerinde `prisma migrate deploy` ile uygulandı.

#### 3. Backend Modülleri

NestJS 11 üzerinde aşağıdaki modüller yazıldı (`utep-backend/src/`):

* **auth:** kayıt, giriş, refresh (rotasyon, yeniden kullanım tespitinde tüm oturumların iptali), çıkış. Access token 15 dk, refresh token 30 gün.
* **users:** `GET /users/me`.
* **universities:** üniversite listesi ve fakülte/bölüm ağacı (salt okunur).
* **clubs:** kulüp oluşturma, listeleme, detay, güncelleme, takip, üyelik, üyelik ayrılma, üye çıkarma, yönetilen kulüpler.
* **presidency:** kulüp başkanlığı devir talebi, listeleme, iptal, yönetici onayı/reddi.
* **events:** etkinlik oluşturma, listeleme, detay, düzenleme, iptal, silme. Etkinlik bitişini takip eden zamanlayıcı (`event-lifecycle.service`) süresi biten etkinlikleri `COMPLETED` yapar.
* **applications:** başvuru, başvuru geri çekme, kabul, reddetme, bekleme listesine alma, kapasite kontrolü (`capacity.service`).
* **attendance:** katılım listesi, QR token ile yoklama tarama (`qr-token.ts`), katılım düzeltme.
* **admin:** üniversite/fakülte/bölüm ekleme, kulüp onayı/reddi/askıya alma, devir taleplerini yönetme, etkinlik iptali, kulüp üyesi ekleme/çıkarma.
* **common:** ortam değişkenleri, isteğe bağlı JWT guard, Swagger kurulumu.

Toplam 4 controller grubu için 50'den fazla uç nokta tanımlandı. Uç nokta listesi [API endpoint dokümanlarında](../docs/api-endpoints) ve Swagger'da yer alır.

#### 4. Test

* `test/` altında e2e testleri yazıldı: auth, users, universities, clubs, events, applications, attendance, admin, presidency, kulüp yönetimi, geçmiş (`me-history`) ve throttle.
* Auth uçları 20 istek/dk ile sınırlandırıldı (throttle testi mevcut).
* Bu dokümanın yazıldığı sırada e2e testleri yeniden çalıştırılmadı; son durum için `npm run test:e2e` çıktısına bakılmalıdır.

#### 5. Geliştirme Ortamı ve Veri

* Backend `node dist/src/main.js` ile çalıştırılır (`npm run build` sonrası).
* Test sırasında oluşturulan `e2e-` öneki taşıyan üniversiteler ve bağlı kayıtlar (kullanıcı, kulüp, başvuru) geliştirme veritabanından temizlendi.
* Gerçek veri olarak **Fırat Üniversitesi** eklendi: 4 fakülte, 32 bölüm (Mühendislik 12, Eğitim 7, Fen 5, İktisadi ve İdari Bilimler 8). Kaynak: üniversite ve fakülte web siteleri.
* Eklenmeyen 13 fakülte (Tıp, Diş Hekimliği, Eczacılık, İlahiyat vb.) doğrulanamadığı için bekliyor.

#### 6. Durum

| Modül | Backend |
|---|---|
| Auth | tamam |
| Users | tamam (tek uç) |
| Universities | tamam |
| Clubs | tamam |
| Events | tamam |
| Applications | tamam |
| Attendance | tamam |
| Admin | tamam |

### Açık Konular

* Fırat'ın kalan 13 fakültesi.
* Geliştirme veritabanında duran "Test Üniversitesi" kaydının silinmesi kararı.
* Refresh token'ın süresi dolunca mobilde bilgi mesajı gösterilmemesi (backend'de sorun yok, istemci tarafı).

---

## Hafta 3 — Mobil (Android) (21–23 Aralık 2026)

**Dönem:** 21–23 Aralık 2026 (ilk commit'ler: 23 Aralık 2026)

### Bu Hafta Yapılanlar

#### 1. Mobil Teknoloji Kararı Değişti

İlk haftada mobil için React Native + Expo + TypeScript seçilmişti. Bu hafta karar değiştirildi: mobil uygulama **Kotlin + Jetpack Compose** ile native Android olarak yazılacak. Eski Expo projesi (`utep-mobile`) bu projenin dışında kaldı ve yeni kod ondan bağımsız yazıldı.

* Dokümanlar (`docs/technology-stack.md`, `docs/features/`) Kotlin/Compose'a göre güncellendi, Expo'dan kalan ifadeler temizlendi (`a31b3a9`).
* Android projesi başlatıldı: `Utep-android/`, minSdk 26, targetSdk 36, Gradle Kotlin DSL ve version catalog (`63293a8`).

[teknoloji tablosu](../docs/technology-stack.md)

#### 2. Android Projesi ve Kütüphaneler

* AGP 9.0.1, Kotlin 2.0.21, Compose BOM 2024.09.00, Navigation Compose 2.8.9.
* Retrofit 2.11.0 + OkHttp 4.12.0, kotlinx.serialization 1.7.3, coroutines 1.9.0.
* Jetpack DataStore 1.1.1, Hilt 2.57.2, Hilt Navigation Compose 1.2.0.
* Test: JUnit, coroutines-test, MockWebServer 4.12.0.

#### 3. Giriş ve Kayıt Ekranları

* Backend sözleşmesine göre giriş ve kayıt ekranları yazıldı. Eski Expo koduna bakılmadı.
* Giriş: üniversite seçimi, öğrenci numarası, şifre.
* Kayıt: üniversite → fakülte → bölüm seçimi (üniversite ağacından), ad, soyad, öğrenci numarası, e-posta, şifre. İstemci tarafı doğrulama backend kurallarını yansıtır.
* Başlangıç ekranı, giriş ve kayıt ekranları arasında gezinti (Navigation Compose).

#### 4. Token ve Oturum

* Giriş ve kayıt yanıtındaki access ve refresh token oturum olarak saklanır.
* Yetkili isteklere `Authorization: Bearer` başlığı eklenir (`AuthInterceptor`).
* 401 gelince refresh token ile yeni token çifti alınır ve istek bir kez tekrarlanır (`TokenAuthenticator`). Refresh token döner, eskisi iptal edilir.
* Refresh token da reddedilirse oturum temizlenir ve başlangıç ekranına dönülür. Ağ hatasında oturum korunur.
* Çıkış: yerel oturum hemen silinir, sunucuda refresh token arka planda iptal edilir.
* Açılışta `GET /users/me` ile oturum sunucuda doğrulanır.

#### 5. Depolama ve Enjeksiyon Değişikliği

İlk uygulama `EncryptedSharedPreferences` ve elle yazılmış bir `AppContainer` kullanıyordu. Dokümanlardaki kararlara uyması için değiştirildi:

* Oturum, Jetpack DataStore içinde tutulur; JSON, Android Keystore anahtarıyla (AES-256-GCM) şifrelenir (`SecureSessionStorage`).
* Bağımlılık enjeksiyonu Hilt ile yapılır (`UtepApp`, `MainActivity`, ViewModel'ler, `NetworkModule`, `SessionModule`).
* Açılışta oturum asenkron yüklenir; yükleme bitmeden navigasyon başlamaz.

#### 6. Bilinen Sorun ve Geçici Çözüm

Hilt Gradle eklentisi AGP 9 ile uyumsuz (`BaseExtension not found`, Dagger issue #4944). Geçici çözüm: `gradle.properties` içinde `android.newDsl=false` ve `android.builtInKotlin=false`, Kotlin JVM hedefi 11. Hilt AGP 9 desteği getirince bu bayraklar kaldırılmalı.

#### 7. Test

**Birim testleri:** `TokenAuthenticatorTest` 5 test (Bearer ekleme, 401'de tek yenileme, refresh reddinde oturum temizleme, tekrar denemede vazgeçme, auth uçlarında yenilememe) ve örnek test. 6/6 geçti.

**Cihaz testi (fiziksel cihaz, yerel backend):**

* Giriş: başarılı, ana ekranda kullanıcı görüldü.
* Uygulama force-stop sonrası yeniden açılınca oturum korundu.
* Kayıt: başarılı, yeni kullanıcı ve refresh token veritabanında doğrulandı.
* Veritabanı dökümünde token ve e-posta düz metin olarak bulunmadı.
* Çıkış: başlangıç ekranına dönüldü, sunucuda refresh token iptal edildi.
* Önceki denemede kayıt ekranında "Üniversite listesi yüklenemedi" hatası çıktı; sebep ADB port yönlendirmesinin düşmesiydi, uygulama hatası değildi.

#### 8. Git ve Branch

* PR #1 (`1-mvp-backend`) 23 Aralık 2026'da `main`'e birleştirildi. İçerik: backend projesi, Android iskeleti ve dokümanlar.
* Yeni branch `android-auth-hilt-datastore` açıldı. İki commit: dokümanların Hilt/DataStore kararlarıyla hizalanması (`fbaba2e`) ve Android giriş/kayıt/oturum kodu (`2d2c87f`).
* Bu branch henüz push edilmedi ve PR açılmadı.

#### 9. Durum

| Feature | Android |
|---|---|
| Auth | giriş, kayıt, oturum kalıcılığı, token yenileme, çıkış tamam |
| Universities | tamam (yalnızca okuma) |
| Users | kısmen (profil ekranı yok) |
| Events, Clubs, Applications, Attendance, Admin, Club Management | yok |

### Açık Konular

* `android-auth-hilt-datastore` branch'inin push edilmesi ve PR açılması.
* Access token süresi dolmadan proaktif yenileme yok (yalnızca 401 ile yenileniyor).
* Keystore anahtarı kaybolursa oturumun okunamaması; kullanıcı yeniden giriş yapar.
* Ana ekran hâlâ yer tutucu.

---

## Sonraki Hafta

Dokümanlara göre sıradaki mobil feature **Events**: backend'de tamam, Android'de yok.

1. Etkinlik listesi ve detay ekranı (salt okunur).
2. Etkinlik başvurusu (Applications), backend hazır.
3. Fırat'ın kalan fakülteleri ve "Test Üniversitesi" kararı.
