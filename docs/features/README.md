# Feature Dokümanları

UTEP'in backend ve mobil uygulaması feature-based mimariyle düzenlenir. Her feature'ın kapsamı, işlevi ve durumu bu klasördeki bir dosyada tanımlanır.

| Feature | Backend modülü | Mobil feature | Doküman |
|---|---|---|---|
| Auth | `auth` | `features/auth` | [auth.md](auth.md) |
| Users | `users` | `features/users` | [users.md](users.md) |
| Universities | `universities` | `features/universities` | [universities.md](universities.md) |
| Clubs | `clubs` | `features/clubs` | [clubs.md](clubs.md) |
| Events | `events` | `features/events` | [events.md](events.md) |
| Applications | `applications` | `features/applications` | [applications.md](applications.md) |
| Attendance | `attendance` | `features/attendance` | [attendance.md](attendance.md) |
| Admin | `admin` | `features/admin` | [admin.md](admin.md) |
| Club Management | — (backend'de ayrı modül yok) | `features/club-management` | [club-management.md](club-management.md) |

Durumlar dosyaların sonundaki "Durum" bölümünde yazılıdır. Gereksinim referansları `requirements.md` bölüm numaralarıdır.

Mimari kararlar: [backend/backend-architecture.md](../backend/backend-architecture.md).
