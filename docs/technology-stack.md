# UTEP — Technology Stack

## 1. Genel Teknoloji Yapısı

UTEP, mobil istemci ve REST API tabanlı backend mimarisinden oluşur.

```text
Kotlin / Jetpack Compose (Android)
        │
        │ HTTP / JSON
        ▼
REST API
        │
        ▼
NestJS / Node.js
        │
        ▼
PostgreSQL
```

Backend tarafının ana programlama dili **TypeScript**, mobil tarafın ana programlama dili ise **Kotlin** olacaktır. İki taraf yalnızca REST API üzerinden haberleşir.

---

## 2. Mobil Uygulama

* **Platform:** Android (native)
* **Programlama dili:** Kotlin
* **UI:** Jetpack Compose (Material 3)
* **Minimum Android sürümü:** Android 8.0 / API 26
* **Target Android sürümü:** API 36
* **Build sistemi:** Gradle (Kotlin DSL) ve Version Catalog (`gradle/libs.versions.toml`)
* **Backend iletişimi:** REST API üzerinden HTTP/JSON

Mobil uygulama Expo / React Native kullanmaz. Ek kütüphaneler ihtiyaç doğdukça, her biri için gerekçesiyle birlikte aşağıdaki tabloya eklenecektir.

### Kütüphane Kararları

| Alan | Kütüphane | Gerekçe |
|---|---|---|
| Navigasyon | Navigation Compose | Compose ile resmi navigasyon; tip güvenli route'lar |
| Ağ | Retrofit + OkHttp | REST API istemcisi; token yenileme için OkHttp `Authenticator` |
| JSON | kotlinx.serialization | Kotlin'e özel, reflection'sız serileştirme |
| Asenkron | Kotlin Coroutines + `StateFlow` | ViewModel ve Repository katmanlarında durum yönetimi |
| ViewModel | Lifecycle ViewModel Compose | Ekran durumunun yapılandırma değişikliklerinde (döndürme) korunması |
| Ağ tipleri | `retrofit2-kotlinx-serialization-converter` | Retrofit ile kotlinx.serialization arasında JSON dönüşümü |
| Ağ testi | `okhttp mockwebserver` | Token ekleme ve yenileme (`TokenAuthenticator`) davranışının sahte sunucuyla test edilmesi |
| Dependency Injection | Hilt (`hilt-android` 2.57.2, KSP ile `hilt-compiler`) | Android'de resmi DI çözümü; ViewModel, Repository ve Retrofit enjeksiyonu. AGP 9 ile `android.newDsl=false` gerektirir (bkz. `gradle.properties`) |
| Token saklama | Jetpack DataStore Preferences + Android Keystore (AES-256-GCM) | Oturum JSON olarak Keystore anahtarıyla şifrelenip DataStore'da tutulur; `EncryptedSharedPreferences` kullanılmaz |
| QR okuma | CameraX + ML Kit Barcode Scanning | Etkinlik katılımında QR taraması (bkz. requirements bölüm 15) |
| QR üretme | ZXing core | QR üretimi; üretim yöntemi ve geçerlilik süresi henüz kararlaştırılmadı |
| Unit test | JUnit + MockK | Repository ve ViewModel testleri |
| UI test | Compose UI Test | Ekran ve akış testleri |

Mimari: Her feature (`features/auth`, `features/events` vb.) için ViewModel + Repository yapısı kullanılır. Feature listesi `docs/features/README.md` ile birebir aynıdır.

Lokal geliştirmede Android emülatörü backend'e `localhost` yerine `10.0.2.2:3000` üzerinden erişir.

Mobil uygulamanın TypeScript, Expo veya React Native bağımlılığı yoktur.

---

## 3. Backend

* **Programlama dili:** TypeScript
* **Runtime:** Node.js
* **Framework:** NestJS
* **API yaklaşımı:** REST
* **Veri formatı:** JSON

Backend, UTEP'in etkinlik, başvuru, kapasite, bekleme listesi, katılım ve yetkilendirme gibi iş kurallarını uygulayan ana katman olacaktır.

---

## 4. Veritabanı

* **Database:** PostgreSQL
* **Database erişimi:** Prisma ORM
* **Migration:** Prisma Migrate

UTEP'in ilişkisel domain yapısı nedeniyle ilişkisel veritabanı kullanılacaktır.

Temel veri alanları arasında kullanıcılar, üniversiteler, kulüpler, kulüp üyelikleri, etkinlikler, başvurular ve katılım kayıtları bulunur.

---

## 5. Validation

Backend tarafında gelen verilerin runtime doğrulaması için **Zod** kullanılacaktır.

TypeScript'in compile-time type checking özelliği ile runtime validation birbirinden ayrı tutulacaktır.

---

## 6. Authentication

Kimlik doğrulama için **JWT tabanlı authentication** kullanılacaktır.

Token yapısı:

* Kısa ömürlü **Access Token**
* Uzun ömürlü **Refresh Token**

NestJS tarafında JWT authentication için Passport entegrasyonu kullanılacaktır.

Refresh token mekanizması sayesinde access token süresi dolduğunda kullanıcının tekrar giriş yapması gerekmeyecektir.

---

## 7. Authorization

Yetkilendirme, sistem rolü ve kulüp yöneticiliği ayrımını koruyacaktır.

### System Role

* `USER`
* `ADMIN`

### Club Member Role

* `PRESIDENT`
* `VICE_PRESIDENT`
* `MANAGER`

Kulüp yöneticiliği kullanıcının global rolü değildir.

Bir kullanıcının farklı kulüplerde farklı yöneticilik rolleri bulunabilir.

Etkinlik ve başvuru yönetimi gibi kulüp işlemlerinde kullanıcının ilgili kulübün aktif yöneticisi olup olmadığı kontrol edilecektir.

---

## 8. API Documentation

REST API için **OpenAPI / Swagger** kullanılacaktır.

API endpoint'leri, request/response modelleri ve ilgili API davranışları dokümante edilecektir.

---

## 9. Testing

Backend için NestJS ekosistemiyle uyumlu test altyapısı kullanılacaktır.

Test yaklaşımında özellikle iş kuralları ve kritik akışlar önemlidir:

* Başvuru oluşturma
* Kapasite kontrolü
* Waitlist
* Başvuru durum geçişleri
* Başvuru geri çekme
* Yetki kontrolleri
* Katılım
* Etkinlik lifecycle işlemleri

---

## 10. Local Development

İlk geliştirme ortamı tamamen local olacaktır.

Temel yapı:

```text
Android (Kotlin / Jetpack Compose)
        │
        ▼
Local NestJS API
        │
        ▼
PostgreSQL
```

PostgreSQL local geliştirme ortamında **Docker** üzerinden çalıştırılacaktır.

Production ortamı ve deployment teknolojileri geliştirme aşamasında ayrıca belirlenecektir.

---

## 11. TypeScript Yaklaşımı

Backend tarafında TypeScript'in strict type checking özellikleri kullanılacaktır.

Özellikle:

* `strict`
* `noUncheckedIndexedAccess`
* `exactOptionalPropertyTypes`

ayarlarının kullanılması hedeflenmektedir.

Mobil taraf Kotlin kullandığı için TypeScript ayarları mobil projeyi kapsamaz; Kotlin derleyici ve lint ayarları Android projesinin kendi Gradle yapılandırmasında tutulur.

---

## 12. Teknoloji Seçim İlkesi

UTEP'te kullanılacak teknolojiler:

1. Mevcut domain ve business rule'lara uygun olmalıdır.
2. Projenin tek geliştirici tarafından sürdürülebilmesine uygun olmalıdır.
3. Birbirleriyle uyumlu ve stabil sürümlerden seçilmelidir.
4. Gereksiz teknoloji ve abstraction eklenmemelidir.
5. Local geliştirme kolay olmalıdır.
6. Projenin ileride birden fazla üniversiteyi desteklemesine engel oluşturmamalıdır.

Exact package sürümleri proje kurulumu sırasında uyumlu stabil sürümler olarak belirlenecek ve package lock dosyası ile sabitlenecektir.
