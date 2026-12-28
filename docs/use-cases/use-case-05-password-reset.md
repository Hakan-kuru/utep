# Use Case 05 — Şifremi Unuttum (E-posta ile Kod Doğrulama)

## 1. Amaç

Bu use case, şifresini unutan kullanıcının kayıtlı e-posta adresine gönderilen tek kullanımlık bir doğrulama kodu ile şifresini sıfırlayıp yeni bir şifre belirlemesini tanımlar.

Akış iki adımdan oluşur: önce kod istenir, sonra kod doğrulanır ve yeni şifre belirlenir.

---

# 2. Aktörler

## Ana Aktör

* Kullanıcı (öğrenci veya kulüp yöneticisi)

## İlgili Aktörler

* Sistem (backend)
* E-posta gönderim servisi

---

# 3. Ön Koşullar

* Kullanıcının hesabı mevcut olmalıdır.
* Hesapta e-posta adresi kayıtlı olmalıdır (bkz. Açık Noktalar).
* Kullanıcı giriş yapmamış olabilir; bu use case oturum gerektirmez.

---

# 4. Akış

## 4.1. Kod İsteme

1. Kullanıcı giriş ekranındaki "Şifremi unuttum" bağlantısına dokunur.
2. Kullanıcı e-posta adresini girer ve gönderir.
3. Sistem, e-posta adresiyle eşleşen bir hesap varsa 6 haneli sayısal bir kod üretir ve e-postayla gönderir.
4. Sistem her durumda aynı yanıtı döner: "Bu adres kayıtlıysa doğrulama kodu gönderildi." Böylece hangi e-postaların kayıtlı olduğu dışarıdan anlaşılamaz.
5. Kullanıcı kod giriş ekranına geçer.

## 4.2. Kodu Doğrulama ve Yeni Şifre Belirleme

1. Kullanıcı e-postasındaki 6 haneli kodu ve yeni şifresini (tekrar ile birlikte) girer.
2. Sistem kodu doğrular. Kod doğruysa, süresi dolmamışsa ve hakkı kalmışsa:
   - Yeni şifreyi kaydeder (şifre hash'lenir).
   - Kodu kullanılmış olarak işaretler.
   - Kullanıcının tüm aktif oturumlarını (refresh token'ları) iptal eder.
3. Sistem kullanıcıyı giriş ekranına yönlendirir ve "Şifreniz güncellendi" mesajı gösterir.

---

# 5. Kurallar

## 5.1. Kod

* Kod 6 haneli sayısaldır ve kriptografik olarak rastgele üretilir.
* Kod 10 dakika geçerlidir.
* Kod veritabanında düz metin olarak tutulmaz; hash'i saklanır.
* Kod tek kullanımlıktır. Başarılı sıfırlamadan sonra veya yeni kod istendiğinde önceki kod geçersiz olur.
* Yanlış kod girişi en fazla 5 kez denenebilir. Beşinci hatadan sonra kod geçersiz olur ve kullanıcı yeni kod istemek zorundadır.

## 5.2. İstek Sınırı

* Aynı e-posta adresi için en fazla 1 dakikada bir kod gönderilir.
* Auth uçlarındaki genel sınır (dakikada 20 istek) bu uçlara da uygulanır.

## 5.3. Yeni Şifre

* Şifre kayıt olurken uygulanan kuralları taşır: 8–72 karakter, en az bir harf ve bir rakam.
* Yeni şifre, mevcut şifreyle aynı olamaz.
* Yeni şifre ve tekrarı eşleşmelidir (istemci tarafında kontrol; sunucu da yeniden doğrular).

## 5.4. Güvenlik

* Kod isteme ve kod doğrulama yanıtları, hesabın varlığını ortaya koymaz.
* Başarılı sıfırlama sonrası tüm oturumlar kapanır; başka bir cihazdaki oturum da düşer.
* Sıfırlama olayı kayda alınır (kullanıcı, zaman). Kod ve şifre değerleri kayda yazılmaz.

---

# 6. Alternatif ve Hata Durumları

| Durum | Sonuç |
|---|---|
| E-posta kayıtlı değil | Aynı genel yanıt döner, e-posta gönderilmez |
| Kod süresi dolmuş | "Kodun süresi doldu, yeni kod isteyin" |
| Yanlış kod (1–4 deneme) | "Kod hatalı" ve kalan hak bilgisi |
| Yanlış kod (5. deneme) | Kod geçersiz olur, yeni kod istenmesi gerekir |
| Yeni şifre kurallara uymuyor | Alan bazlı hata, şifre değişmez |
| Yeni şifre eski şifreyle aynı | Hata, şifre değişmez |
| Kod isteği çok sık | "Lütfen bir dakika sonra tekrar deneyin" |
| E-posta gönderimi başarısız | Genel hata mesajı, kullanıcı tekrar deneyebilir |

---

# 7. Kararlar

* **E-posta zorunlu:** Kayıtta e-posta zorunludur. Mevcut hesaplar temizlenir (silme kapsamı onay bekliyor).
* **Doğrulama:** Hesaplar doğrulanmadan kullanılabilir. Doğrulama profilden, 6 haneli kodla yapılır.
* **Sıfırlama yalnızca doğrulanmış adrese gider:** Doğrulanmamış adres başkasına ait olabilir; oraya giden kod hesabı ele geçirtir. Doğrulanmamış hesap şifresini e-postayla sıfırlayamaz.
* **Gönderim:** Resend HTTP API (`RESEND_API_KEY`, `MAIL_FROM`). Geliştirmede anahtar yoksa kod backend loguna yazılır.

# 8. Related

* `features/auth.md` — giriş, kayıt ve oturum kuralları
* `UC01` — hesap olmadan etkinlik işlemleri yapılamaz; giriş akışının devamı
