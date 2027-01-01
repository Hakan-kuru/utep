-- Kimlik doğrulama Firebase Auth'a taşındı: parola, yenileme token'ları ve e-posta kodları artık yerelde tutulmuyor.
-- Yerel geliştirme veritabanında kullanıcı yoktu; passwordHash kaldırılırken veri kaybı olmaz.
DROP TABLE "RefreshToken";
DROP TABLE "EmailCode";
DROP TYPE "EmailCodePurpose";
ALTER TABLE "User" DROP COLUMN "passwordHash";
