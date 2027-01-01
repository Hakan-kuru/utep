// Usage: npm run seed:demo
// Yerel geliştirme için demo verisi: üniversite, kulüpler, etkinlikler, başvurular ve her rol için
// hesap (Firebase + veritabanı). Bir kez çalışır; demo üniversite zaten varsa hiçbir şey yapmaz.
import 'dotenv/config';
import { readFileSync } from 'fs';
import { cert, getApps, initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { PrismaPg } from '@prisma/adapter-pg';
import {
  ApplicationStatus,
  ApplicationType,
  AttendanceStatus,
  ClubApplicationStatus,
  ClubMemberRole,
  EventStatus,
  EventType,
  PrismaClient,
  SystemRole,
} from '../generated/prisma/client';

// Şifre repoda tutulmaz: DEMO_PASSWORD ortam değişkeninden alınır.
const PASSWORD = process.env.DEMO_PASSWORD ?? '';
if (PASSWORD.length < 6) {
  throw new Error('DEMO_PASSWORD ortam değişkeni en az 6 karakter olmalı (Firebase kuralı).');
}
const UNIVERSITY = 'Demo Üniversitesi';
const DAY = 24 * 60 * 60 * 1000;
const now = Date.now();
const at = (days: number, hours = 0) => new Date(now + days * DAY + hours * 60 * 60 * 1000);

type DemoUser = {
  key: string;
  email: string;
  firstName: string;
  lastName: string;
  studentNumber: string;
  role: SystemRole;
  verified: boolean;
  department: string;
};

const USERS: DemoUser[] = [
  { key: 'admin', email: 'admin@example.com', firstName: 'Ada', lastName: 'Yönetici', studentNumber: '1000001', role: SystemRole.ADMIN, verified: true, department: 'Bilgisayar Mühendisliği' },
  { key: 'president', email: 'baskan@example.com', firstName: 'Burak', lastName: 'Başkan', studentNumber: '1000002', role: SystemRole.USER, verified: true, department: 'Bilgisayar Mühendisliği' },
  { key: 'vice', email: 'yardimci@example.com', firstName: 'Zeynep', lastName: 'Yardımcı', studentNumber: '1000003', role: SystemRole.USER, verified: true, department: 'Bilgisayar Mühendisliği' },
  { key: 'manager', email: 'yonetici@example.com', firstName: 'Mert', lastName: 'Sorumlu', studentNumber: '1000004', role: SystemRole.USER, verified: true, department: 'Elektrik-Elektronik Mühendisliği' },
  { key: 'robotPresident', email: 'robotbaskan@example.com', firstName: 'Ece', lastName: 'Robotçu', studentNumber: '1000005', role: SystemRole.USER, verified: true, department: 'Elektrik-Elektronik Mühendisliği' },
  { key: 'student', email: 'ogrenci@example.com', firstName: 'Can', lastName: 'Öğrenci', studentNumber: '1000006', role: SystemRole.USER, verified: true, department: 'Bilgisayar Mühendisliği' },
  { key: 'student2', email: 'ogrenci2@example.com', firstName: 'Elif', lastName: 'Katılımcı', studentNumber: '1000007', role: SystemRole.USER, verified: true, department: 'Elektrik-Elektronik Mühendisliği' },
  { key: 'applicant', email: 'yeni@example.com', firstName: 'Yusuf', lastName: 'Yeni', studentNumber: '1000008', role: SystemRole.USER, verified: false, department: 'Bilgisayar Mühendisliği' },
];

async function ensureFirebaseUser(u: DemoUser): Promise<string> {
  const auth = getAuth();
  try {
    const existing = await auth.getUserByEmail(u.email);
    await auth.updateUser(existing.uid, { password: PASSWORD, emailVerified: u.verified, displayName: `${u.firstName} ${u.lastName}` });
    return existing.uid;
  } catch (error) {
    if ((error as { code?: string }).code !== 'auth/user-not-found') throw error;
  }
  const created = await auth.createUser({
    email: u.email,
    password: PASSWORD,
    emailVerified: u.verified,
    displayName: `${u.firstName} ${u.lastName}`,
  });
  return created.uid;
}

async function main() {
  const prisma = new PrismaClient({
    adapter: new PrismaPg({ connectionString: process.env.DATABASE_URL }),
  });

  try {
    if (await prisma.university.findUnique({ where: { name: UNIVERSITY } })) {
      console.log(`"${UNIVERSITY}" zaten var; seed atlandı.`);
      return;
    }

    if (!getApps().length) {
      const serviceAccount = JSON.parse(readFileSync(process.env.FIREBASE_SERVICE_ACCOUNT_PATH!, 'utf8'));
      initializeApp({ credential: cert(serviceAccount) });
    }

    const university = await prisma.university.create({ data: { name: UNIVERSITY } });
    const faculty = await prisma.faculty.create({
      data: { name: 'Mühendislik Fakültesi', universityId: university.id },
    });
    const bilgisayar = await prisma.department.create({ data: { name: 'Bilgisayar Mühendisliği', facultyId: faculty.id } });
    const elektrik = await prisma.department.create({ data: { name: 'Elektrik-Elektronik Mühendisliği', facultyId: faculty.id } });
    const departments: Record<string, string> = {
      'Bilgisayar Mühendisliği': bilgisayar.id,
      'Elektrik-Elektronik Mühendisliği': elektrik.id,
    };

    const users: Record<string, { id: string }> = {};
    for (const u of USERS) {
      const firebaseUid = await ensureFirebaseUser(u);
      users[u.key] = await prisma.user.create({
        data: {
          universityId: university.id,
          departmentId: departments[u.department],
          email: u.email,
          firstName: u.firstName,
          lastName: u.lastName,
          studentNumber: u.studentNumber,
          systemRole: u.role,
          emailVerifiedAt: u.verified ? new Date() : null,
          firebaseUid,
        },
      });
    }

    const clubA = await prisma.club.create({
      data: {
        universityId: university.id,
        representativeId: users.president.id,
        name: 'Yazılım Kulübü',
        description: 'Yazılım geliştirme, hackathon ve teknik seminerler.',
      },
    });
    const clubB = await prisma.club.create({
      data: {
        universityId: university.id,
        representativeId: users.robotPresident.id,
        name: 'Robotik Kulübü',
        description: 'Robot yarışmaları ve atölye çalışmaları.',
      },
    });
    await prisma.clubMember.createMany({
      data: [
        { userId: users.president.id, clubId: clubA.id, role: ClubMemberRole.PRESIDENT },
        { userId: users.vice.id, clubId: clubA.id, role: ClubMemberRole.VICE_PRESIDENT },
        { userId: users.manager.id, clubId: clubA.id, role: ClubMemberRole.MANAGER },
        { userId: users.robotPresident.id, clubId: clubB.id, role: ClubMemberRole.PRESIDENT },
      ],
    });

    await prisma.clubApplication.create({
      data: {
        universityId: university.id,
        applicantId: users.applicant.id,
        representativeId: users.applicant.id,
        name: 'Fotoğrafçılık Kulübü',
        description: 'Kampüs fotoğrafçılığı ve geziler.',
        status: ClubApplicationStatus.PENDING,
      },
    });

    await prisma.presidencyTransfer.create({
      data: {
        clubId: clubA.id,
        requestedById: users.president.id,
        candidateId: users.vice.id,
      },
    });

    const seminar = await prisma.event.create({
      data: {
        clubId: clubA.id,
        createdById: users.president.id,
        name: 'Yapay Zekâ Semineri',
        description: 'Üretken yapay zekâ modelleri ve uygulama alanları üzerine giriş seminerleri.',
        eventType: EventType.PHYSICAL,
        location: 'Mühendislik Fakültesi A Blok, Amfi 1',
        startAt: at(7, 14),
        endAt: at(7, 16),
        applicationStartAt: at(-1),
        applicationEndAt: at(6),
        applicationType: ApplicationType.PUBLIC,
        capacity: 50,
        status: EventStatus.PUBLISHED,
      },
    });
    const hackathon = await prisma.event.create({
      data: {
        clubId: clubA.id,
        createdById: users.vice.id,
        name: 'Online Hackathon',
        description: '48 saatlik çevrim içi hackathon. Başvurular yönetici onayıyla kesinleşir.',
        eventType: EventType.ONLINE,
        onlineLink: 'https://example.com/meet/utep-demo',
        startAt: at(14, 9),
        endAt: at(16, 9),
        applicationStartAt: at(-1),
        applicationEndAt: at(13),
        applicationType: ApplicationType.APPROVAL_REQUIRED,
        capacity: 20,
        status: EventStatus.PUBLISHED,
      },
    });
    await prisma.event.create({
      data: {
        clubId: clubA.id,
        createdById: users.president.id,
        name: 'İptal Edilen Atölye',
        description: 'Bu etkinlik iptal edildi; yalnızca iptal görünümünü denemek için var.',
        eventType: EventType.PHYSICAL,
        location: 'Laboratuvar 3',
        startAt: at(20, 10),
        endAt: at(20, 12),
        applicationStartAt: at(-2),
        applicationEndAt: at(19),
        applicationType: ApplicationType.PUBLIC,
        capacity: 30,
        status: EventStatus.CANCELLED,
      },
    });
    const campus = await prisma.event.create({
      data: {
        clubId: clubA.id,
        createdById: users.president.id,
        name: 'Kış Kampüs Buluşması',
        description: 'Geçen dönemin kapanış buluşması.',
        eventType: EventType.PHYSICAL,
        location: 'Kampüs Bahçesi',
        startAt: at(-10, 10),
        endAt: at(-10, 13),
        applicationStartAt: at(-20),
        applicationEndAt: at(-11),
        applicationType: ApplicationType.PUBLIC,
        capacity: 100,
        status: EventStatus.COMPLETED,
      },
    });
    const robot = await prisma.event.create({
      data: {
        clubId: clubB.id,
        createdById: users.robotPresident.id,
        name: 'Robot Yarışması',
        description: 'Çizgi izleyen robotlar yarışıyor. Katılım ücretsiz.',
        eventType: EventType.PHYSICAL,
        location: 'Spor Salonu',
        startAt: at(30, 9),
        endAt: at(30, 17),
        applicationStartAt: at(-2),
        applicationEndAt: at(25),
        applicationType: ApplicationType.PUBLIC,
        capacity: 80,
        status: EventStatus.PUBLISHED,
      },
    });

    const apply = (eventId: string, userId: string, status: ApplicationStatus) =>
      prisma.application.create({ data: { eventId, userId, status } });

    await apply(seminar.id, users.student.id, ApplicationStatus.ACCEPTED);
    await apply(seminar.id, users.student2.id, ApplicationStatus.WAITLISTED);
    await apply(hackathon.id, users.student.id, ApplicationStatus.PENDING);
    await apply(hackathon.id, users.student2.id, ApplicationStatus.ACCEPTED);
    await apply(robot.id, users.student.id, ApplicationStatus.REJECTED);

    const pastAccepted = await apply(campus.id, users.student.id, ApplicationStatus.ACCEPTED);
    await prisma.attendance.create({ data: { applicationId: pastAccepted.id, status: AttendanceStatus.ATTENDED } });
    const pastAccepted2 = await apply(campus.id, users.student2.id, ApplicationStatus.ACCEPTED);
    await prisma.attendance.create({ data: { applicationId: pastAccepted2.id, status: AttendanceStatus.NOT_ATTENDED } });

    console.log('Demo verisi oluşturuldu.');
    console.log('Şifre: DEMO_PASSWORD ortam değişkeninde verilen değer (tüm hesaplar için aynı).');
    for (const u of USERS) console.log(`  ${u.role === SystemRole.ADMIN ? 'ADMIN' : 'USER '}  ${u.email}`);
  } finally {
    await prisma.$disconnect();
  }
}

main().catch((error) => {
  console.error(error.message ?? error);
  process.exit(1);
});
