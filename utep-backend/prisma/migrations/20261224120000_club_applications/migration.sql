-- Mevcut bekleyen/reddedilmiş kulüp kayıtları (yalnızca test verisi) yeni modelde karşılığı olmayan
-- ClubStatus değerleri taşıdığı için enum değişmeden önce silinir. Onaylı kulüplerin
-- üye, etkinlik ve takip kayıtları bu durumlarda bulunamaz.
DELETE FROM "Club" WHERE "status" IN ('PENDING', 'REJECTED');
-- CreateEnum
CREATE TYPE "ClubApplicationStatus" AS ENUM ('PENDING', 'APPROVED', 'REJECTED');

-- AlterEnum
BEGIN;
CREATE TYPE "ClubStatus_new" AS ENUM ('APPROVED', 'SUSPENDED');
ALTER TABLE "public"."Club" ALTER COLUMN "status" DROP DEFAULT;
ALTER TABLE "Club" ALTER COLUMN "status" TYPE "ClubStatus_new" USING ("status"::text::"ClubStatus_new");
ALTER TYPE "ClubStatus" RENAME TO "ClubStatus_old";
ALTER TYPE "ClubStatus_new" RENAME TO "ClubStatus";
DROP TYPE "public"."ClubStatus_old";
ALTER TABLE "Club" ALTER COLUMN "status" SET DEFAULT 'APPROVED';
COMMIT;

-- AlterTable
ALTER TABLE "Club" ALTER COLUMN "status" SET DEFAULT 'APPROVED';

-- CreateTable
CREATE TABLE "ClubApplication" (
    "id" TEXT NOT NULL,
    "universityId" TEXT NOT NULL,
    "applicantId" TEXT NOT NULL,
    "representativeId" TEXT NOT NULL,
    "name" TEXT NOT NULL,
    "description" TEXT,
    "status" "ClubApplicationStatus" NOT NULL DEFAULT 'PENDING',
    "clubId" TEXT,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "reviewedAt" TIMESTAMP(3),

    CONSTRAINT "ClubApplication_pkey" PRIMARY KEY ("id")
);

-- CreateIndex
CREATE UNIQUE INDEX "ClubApplication_clubId_key" ON "ClubApplication"("clubId");

-- CreateIndex
CREATE INDEX "ClubApplication_universityId_status_idx" ON "ClubApplication"("universityId", "status");

-- AddForeignKey
ALTER TABLE "ClubApplication" ADD CONSTRAINT "ClubApplication_universityId_fkey" FOREIGN KEY ("universityId") REFERENCES "University"("id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "ClubApplication" ADD CONSTRAINT "ClubApplication_applicantId_fkey" FOREIGN KEY ("applicantId") REFERENCES "User"("id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "ClubApplication" ADD CONSTRAINT "ClubApplication_representativeId_fkey" FOREIGN KEY ("representativeId") REFERENCES "User"("id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "ClubApplication" ADD CONSTRAINT "ClubApplication_clubId_fkey" FOREIGN KEY ("clubId") REFERENCES "Club"("id") ON DELETE SET NULL ON UPDATE CASCADE;


