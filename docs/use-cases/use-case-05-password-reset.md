# Use Case 05 — Şifremi Unuttum (Firebase Bağlantısı ile)

## 1. Amaç

Şifresini unutan kullanıcının, kayıtlı e-posta adresine gelen tek kullanımlık bağlantı ile yeni bir şifre belirlemesini tanımlar. Sıfırlama Firebase Authentication tarafından yapılır; uygulama ve backend kod üretmez, kod saklamaz.

---

# 2. Aktörler

## Ana Aktör

* Kullanıcı (öğrenci veya kulüp yöneticisi)

## İlgili Aktörler

* Firebase Authentication (bağlantıyı gönderir, şifreyi değiştirir)

---

# 3. Ön Koşullar

* Kullanıcının Firebase hesabı mevcut olmalıdır.
* Kullanıcı giriş yapmamış olabilir; bu use case oturum gerektirmez.

---

# 4. Akış

1. Kullanıcı giriş ekranındaki "Şifremi unuttum" bağlantısına dokunur.
2. Kullanıcı e-posta adresini girir ve "Bağlantı gönder" düğmesine basar.
3. Uygulama `sendPasswordResetEmail` çağrısını yapar. Firebase, adres kayıtlıysa e-postayla sıfırlama bağlantısı gönderir.
4. Uygulama her durumda aynı mesajı gösterir: "Adres kayıtlıysa sıfırlama bağlantısı gönderildi. E-postanızı kontrol edin." Böylece kayıtlı adresler dışarıdan anlaşılamaz.
5. Kullanıcı e-postadaki bağlantıya tıklar, Firebase sayfasında yeni şifresini belirler.
6. Kullanıcı uygulamaya dönüp giriş yapar.

---

# 5. Kurallar

* Bağlantı tek kullanımlıktır ve Firebase'in belirlediği süre boyunca geçerlidir.
* Şifre kuralları Firebase'in ayarına göre uygulanır; uygulama tarafında en az 8 karakter, bir harf ve bir rakam kontrolü yapılır.
* Sıfırlama sonrası eski şifreyle giriş yapılamaz. Mevcut oturumların sonlanıp sonlanmayacağı Firebase ayarına bağlıdır.
* İstek sınırı Firebase tarafından uygulanır; çok fazla istekte uygulama "Çok fazla deneme yapıldı" mesajı gösterir.

---

# 6. Alternatif ve Hata Durumları

| Durum | Sonuç |
|---|---|
| E-posta kayıtlı değil | Aynı genel mesaj gösterilir; e-posta gönderilmez |
| E-posta biçimi hatalı | Alan altında hata mesajı, istek gönderilmez |
| Çok fazla istek | "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin" |
| Ağ hatası | "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin" |
| Bağlantı süresi dolmuş | Firebase sayfası hatayı gösterir; kullanıcı yeniden bağlantı ister |

---

# 7. Kararlar

* **Kod yok:** Sıfırlama e-posta bağlantısı ile yapılır. 6 haneli kod, kod tablosu ve e-posta gönderim servisi (Resend) kaldırıldı.
* **Gönderim:** Firebase Authentication. Ek yapılandırma gerekmez; e-posta şablonları Firebase konsolundan düzenlenir.
* **Şifre değişikliği backend'e yansımaz:** Parola Firebase'de tutulduğu için backend tarafında ek işlem yoktur.

# 8. Related

* `features/auth.md` — kimlik mimarisi, giriş, kayıt ve oturum kuralları
* `UC01` — hesap olmadan etkinlik işlemleri yapılamaz; giriş akışının devamı
