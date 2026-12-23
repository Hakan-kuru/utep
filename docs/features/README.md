# Feature Dokümanları

UTEP'in backend ve Android (Kotlin) uygulaması feature-based mimariyle düzenlenir. Her feature'ın kapsamı, işlevi ve durumu bu klasördeki bir dosyada tanımlanır.

Android tarafında her feature, uygulama modülü içinde kendi paketinde yer alır (`feature/<ad>`). Kotlin paket yapısının ayrıntıları ilk feature geliştirildiğinde netleşecektir.

| Feature | Backend modülü | Android feature | Doküman |
|---|---|---|---|
| Auth | `auth` | `feature/auth` | [auth.md](auth.md) |
| Users | `users` | `feature/users` | [users.md](users.md) |
| Universities | `universities` | `feature/universities` | [universities.md](universities.md) |
| Clubs | `clubs` | `feature/clubs` | [clubs.md](clubs.md) |
| Events | `events` | `feature/events` | [events.md](events.md) |
| Applications | `applications` | `feature/applications` | [applications.md](applications.md) |
| Attendance | `attendance` | `feature/attendance` | [attendance.md](attendance.md) |
| Admin | `admin` | `feature/admin` | [admin.md](admin.md) |
| Club Management | — (backend'de ayrı modül yok) | `feature/club-management` | [club-management.md](club-management.md) |

Durumlar dosyaların sonundaki "Durum" bölümünde yazılıdır. Gereksinim referansları `requirements.md` bölüm numaralarıdır.

Mimari kararlar: [backend/backend-architecture.md](../backend/backend-architecture.md).
