# Feature Dokümanları

UTEP'in backend ve Android (Kotlin) uygulaması feature-based mimariyle düzenlenir. Her feature'ın kapsamı, işlevi ve durumu bu klasördeki bir dosyada tanımlanır.

Android tarafında her feature, uygulama modülü içinde kendi paketinde yer alır (`feature/<ad>`). Kotlin paket yapısının ayrıntıları ilk feature geliştirildiğinde netleşecektir.

| Feature | Backend modülü | Android feature | Doküman |
|---|---|---|---|
| Auth | `auth` | `feature/auth` | [auth.md](auth.md) |
| Users | `users` | `feature/users` | [users.md](users.md) |
| Universities | `universities` | `feature/universities` | [universities.md](universities.md) |
| Clubs | `clubs` | `feature/clubs` | [clubs.md](clubs.md) |
| Club Applications | `club-applications` | `feature/clubs` (başvuru), `feature/admin` (onay) | [club-applications.md](club-applications.md) |
| Events | `events` | `feature/events` | [events.md](events.md) |
| Applications | `applications` | `feature/applications` | [applications.md](applications.md) |
| Attendance | `attendance` | `feature/attendance` | [attendance.md](attendance.md) |
| Admin | `admin` | `feature/admin` | [admin.md](admin.md) |
| Club Management | — (backend'de ayrı modül yok) | `feature/club-management` | [club-management.md](club-management.md) |

### Durum özeti (Android)

| Feature | Backend | Android |
|---|---|---|
| Auth | tamam | giriş, kayıt, oturum kalıcılığı, token yenileme, çıkış tamam |
| Universities | tamam | tamam (yalnızca okuma, kayıt ve girişte seçici) |
| Users | tamam | kısmen (profil ekranı yok) |
| Events | tamam | liste ve detay (öğrenci); yönetici etkinlik oluşturma ve yayınlama; başvuru yok |
| Clubs | tamam | kısmen (başvuru formu, yönettiğim kulüpler, üye yönetimi) |
| Club Applications | tamam | başvuru formu ve admin onay listesi tamam |
| Applications | tamam | başvur ve geri çek, başvurularım listesi, yönetici kararları (kabul, red, bekleme) |
| Attendance | tamam | öğrenci yoklama geçmişi ve QR tarama; yönetici dönen QR ve düzeltme (derlendi, cihazda test bekliyor) |
| Admin | tamam | kısmen (kulüp başvuru onayı, doğrudan kulüp açma) |
| Club Management | — | yok |

Eski Expo uygulamasındaki ekranlar iptal edildi; Android durumu yukarıdaki tabloyla eşleşmeyen eski bir ifade görürsen tabloya güven.

Durumlar dosyaların sonundaki "Durum" bölümünde yazılıdır. Gereksinim referansları `requirements.md` bölüm numaralarıdır.

Mimari kararlar: [backend/backend-architecture.md](../backend/backend-architecture.md).
