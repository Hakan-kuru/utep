import { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import { App } from 'supertest/types';
import { AppModule } from '../src/app.module';
import { FirebaseAdminService } from '../src/firebase/firebase-admin.service';
import { fakeFirebase } from './firebase-fake';
import { PrismaService } from '../src/prisma/prisma.service';
import { SystemRole } from '../generated/prisma/client';
import { cleanup, createUser, loginAs, Seed, seedClub, seedUniversity, TestUser } from './helpers';

describe('Clubs (e2e)', () => {
  let app: INestApplication<App>;
  let prisma: PrismaService;
  const tag = `e2e-clubs-${Date.now()}`;
  const http = () => app.getHttpServer();

  let seed: Seed;
  let applicant: TestUser;
  let other: TestUser;
  let newcomer: TestUser;
  let admin: TestUser;
  let applicantToken: string;
  let otherToken: string;
  let newcomerToken: string;
  let adminToken: string;
  let applicationId: string;
  let clubId: string;

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(FirebaseAdminService)
      .useValue(fakeFirebase).compile();
    app = moduleRef.createNestApplication();
    await app.init();
    prisma = app.get(PrismaService);

    seed = await seedUniversity(prisma, tag);
    applicant = await createUser(prisma, seed, tag, 'applicant');
    other = await createUser(prisma, seed, tag, 'other');
    newcomer = await createUser(prisma, seed, tag, 'newcomer');
    admin = await createUser(prisma, seed, tag, 'admin', SystemRole.ADMIN);

    applicantToken = await loginAs(app, applicant);
    otherToken = await loginAs(app, other);
    newcomerToken = await loginAs(app, newcomer);
    adminToken = await loginAs(app, admin);
  });

  afterAll(async () => {
    await cleanup(prisma, tag);
    await app.close();
  });

  it('requires authentication to apply for a club', async () => {
    await request(http()).post('/club-applications').send({ name: 'Anon Club' }).expect(401);
  });

  it('records an application as PENDING with the applicant as representative, and opens no club', async () => {
    const res = await request(http())
      .post('/club-applications')
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ name: `${tag} Robotics` })
      .expect(201);

    applicationId = res.body.id;
    expect(res.body.status).toBe('PENDING');
    expect(res.body.representativeId).toBe(applicant.id);
    expect(res.body.clubId).toBeNull();

    const clubs = await prisma.club.count({ where: { name: `${tag} Robotics` } });
    expect(clubs).toBe(0);
  });

  it('lets the applicant see their own application', async () => {
    const mine = await request(http())
      .get('/me/club-applications')
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);
    expect(mine.body.map((a: { id: string }) => a.id)).toContain(applicationId);
  });

  it('hides pending applications from the public club list', async () => {
    const list = await request(http()).get('/clubs').expect(200);
    expect(list.body.map((c: { name: string }) => c.name)).not.toContain(`${tag} Robotics`);
  });

  it('rejects approval by a non-admin', async () => {
    await request(http())
      .post(`/admin/club-applications/${applicationId}/approve`)
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(403);
  });

  it('approves the application: opens the club and makes the applicant PRESIDENT', async () => {
    const res = await request(http())
      .post(`/admin/club-applications/${applicationId}/approve`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(201);
    expect(res.body.status).toBe('APPROVED');
    expect(res.body.clubId).toEqual(expect.any(String));
    clubId = res.body.clubId;

    const club = await prisma.club.findUniqueOrThrow({ where: { id: clubId } });
    expect(club.name).toBe(`${tag} Robotics`);
    expect(club.status).toBe('APPROVED');
    expect(club.representativeId).toBe(applicant.id);

    const list = await request(http()).get('/clubs').expect(200);
    expect(list.body.map((c: { id: string }) => c.id)).toContain(clubId);

    // The new president can manage members (proves the PRESIDENT membership).
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ userId: other.id, role: 'MANAGER' })
      .expect(201);
  });

  it('refuses to approve or reject an application that is no longer pending', async () => {
    await request(http())
      .post(`/admin/club-applications/${applicationId}/approve`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(409);
    await request(http())
      .post(`/admin/club-applications/${applicationId}/reject`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(409);
  });

  it('rejects an application without opening any club, and then refuses to approve it', async () => {
    const pending = await request(http())
      .post('/club-applications')
      .set('Authorization', `Bearer ${newcomerToken}`)
      .send({ name: `${tag} Chess` })
      .expect(201);

    const rejected = await request(http())
      .post(`/admin/club-applications/${pending.body.id}/reject`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(201);
    expect(rejected.body.status).toBe('REJECTED');
    expect(rejected.body.clubId).toBeNull();

    expect(await prisma.club.count({ where: { name: `${tag} Chess` } })).toBe(0);

    await request(http())
      .post(`/admin/club-applications/${pending.body.id}/approve`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(409);
  });

  it('lets an applicant apply again after a rejection', async () => {
    const res = await request(http())
      .post('/club-applications')
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ name: 'Yeniden Başvuru Kulübü' })
      .expect(201);
    expect(res.body.status).toBe('PENDING');
    expect(res.body.clubId).toBeNull();

    await request(http())
      .post(`/admin/club-applications/${res.body.id}/reject`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(201);
  });

  it('lists applications for the admin, filtered by status', async () => {
    const pendingOnly = await request(http())
      .get('/admin/club-applications?status=PENDING')
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);
    expect(pendingOnly.body.every((a: { status: string }) => a.status === 'PENDING')).toBe(true);
    expect(pendingOnly.body.map((a: { id: string }) => a.id)).not.toContain(applicationId);
  });

  it('follows and unfollows a club idempotently', async () => {
    await request(http())
      .post(`/clubs/${clubId}/follow`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(204);
    await request(http())
      .post(`/clubs/${clubId}/follow`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(204);

    const follows = await request(http())
      .get('/me/follows')
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(200);
    expect(follows.body.map((c: { id: string }) => c.id)).toEqual([clubId]);

    await request(http())
      .delete(`/clubs/${clubId}/follow`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(204);
    const after = await request(http())
      .get('/me/follows')
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(200);
    expect(after.body).toEqual([]);
  });

  it('lets a manager (not a president) add no one', async () => {
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${otherToken}`)
      .send({ userId: newcomer.id, role: 'MANAGER' })
      .expect(403);
  });

  it('only the president can assign a vice president', async () => {
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ userId: other.id, role: 'VICE_PRESIDENT' })
      .expect(201);

    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${otherToken}`)
      .send({ userId: newcomer.id, role: 'VICE_PRESIDENT' })
      .expect(403);
  });

  it('does not let a vice president change their own role', async () => {
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${otherToken}`)
      .send({ userId: other.id, role: 'MANAGER' })
      .expect(403);
  });

  it('lets a vice president add a manager and remove them again', async () => {
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${otherToken}`)
      .send({ userId: newcomer.id, role: 'MANAGER' })
      .expect(201);

    await request(http())
      .delete(`/clubs/${clubId}/members/${newcomer.id}`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(204);
  });

  it('never removes the president', async () => {
    await request(http())
      .delete(`/clubs/${clubId}/members/${applicant.id}`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(400);
  });

  it('refuses to change the president’s own role', async () => {
    await request(http())
      .post(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ userId: applicant.id, role: 'MANAGER' })
      .expect(409);
  });

  it('lists the active roster for managers only', async () => {
    const res = await request(http())
      .get(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);

    const president = res.body.find((m: { user: { id: string } }) => m.user.id === applicant.id);
    expect(president.role).toBe('PRESIDENT');
    expect(res.body.every((m: { leftAt?: unknown }) => m.leftAt === undefined)).toBe(true);

    await request(http())
      .get(`/clubs/${clubId}/members`)
      .set('Authorization', `Bearer ${newcomerToken}`)
      .expect(403);
  });

  it('lets the president search candidates by name and shows their current role', async () => {
    const res = await request(http())
      .get(`/clubs/${clubId}/member-candidates`)
      .query({ q: 'other' })
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);

    const found = res.body.find((u: { id: string }) => u.id === other.id);
    expect(found).toBeDefined();
    expect(found.clubRole).toBe('VICE_PRESIDENT');
    expect(res.body.some((u: { id: string }) => u.id === applicant.id)).toBe(false);
  });

  it('never offers the searching user to themselves', async () => {
    const res = await request(http())
      .get(`/clubs/${clubId}/member-candidates`)
      .query({ q: 'applicant' })
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);
    expect(res.body.some((u: { id: string }) => u.id === applicant.id)).toBe(false);
  });

  it('finds a candidate by exact student number and refuses searches from non-managers', async () => {
    const res = await request(http())
      .get(`/clubs/${clubId}/member-candidates`)
      .query({ q: newcomer.studentNumber })
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);
    expect(res.body.map((u: { id: string }) => u.id)).toEqual([newcomer.id]);
    expect(res.body[0].clubRole).toBeNull();

    await request(http())
      .get(`/clubs/${clubId}/member-candidates`)
      .query({ q: 'other' })
      .set('Authorization', `Bearer ${newcomerToken}`)
      .expect(403);
  });

  it('rejects a candidate query shorter than two characters', async () => {
    await request(http())
      .get(`/clubs/${clubId}/member-candidates`)
      .query({ q: 'a' })
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(400);
  });

  it('lets an admin search users by name, and refuses non-admins', async () => {
    const res = await request(http())
      .get('/admin/users')
      .query({ q: 'newcomer' })
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);
    expect(res.body.map((u: { id: string }) => u.id)).toContain(newcomer.id);

    await request(http())
      .get('/admin/users')
      .query({ q: 'newcomer' })
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(403);

    await request(http())
      .get('/admin/users')
      .query({ q: 'n' })
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(400);
  });

  it('refuses direct club creation by a non-admin', async () => {
    await request(http())
      .post('/admin/clubs')
      .set('Authorization', `Bearer ${applicantToken}`)
      .send({ name: 'Yetkisiz Kulüp', presidentId: newcomer.id })
      .expect(403);
  });

  it('lets an admin open a club directly, with the given user as president', async () => {
    const res = await request(http())
      .post('/admin/clubs')
      .set('Authorization', `Bearer ${adminToken}`)
      .send({ name: 'Doğrudan Kulüp', description: 'Admin açtı', presidentId: newcomer.id })
      .expect(201);
    expect(res.body.status).toBe('APPROVED');
    expect(res.body.representativeId).toBe(newcomer.id);

    // The named president can manage members right away (proves the PRESIDENT membership).
    await request(http())
      .post(`/clubs/${res.body.id}/members`)
      .set('Authorization', `Bearer ${newcomerToken}`)
      .send({ userId: other.id, role: 'MANAGER' })
      .expect(201);
  });

  it('refuses a direct club for an unknown president and a too-short name', async () => {
    await request(http())
      .post('/admin/clubs')
      .set('Authorization', `Bearer ${adminToken}`)
      .send({ name: 'Bilinmeyen Başkan', presidentId: '00000000-0000-4000-8000-000000000000' })
      .expect(404);

    await request(http())
      .post('/admin/clubs')
      .set('Authorization', `Bearer ${adminToken}`)
      .send({ name: 'A', presidentId: newcomer.id })
      .expect(400);
  });

  it('suspends an approved club, hides it, and reactivates it without creating a new club', async () => {
    const clubsBefore = await prisma.club.count({ where: { universityId: seed.universityId } });

    await request(http())
      .post(`/admin/clubs/${clubId}/suspend`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);
    await request(http())
      .get('/clubs')
      .expect(200)
      .expect((res) => {
        expect(res.body.map((c: { id: string }) => c.id)).not.toContain(clubId);
      });

    await request(http())
      .post(`/admin/clubs/${clubId}/reactivate`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);

    // Yeniden etkinleştirme yeni kulüp açmaz.
    expect(await prisma.club.count({ where: { universityId: seed.universityId } })).toBe(clubsBefore);

    await request(http())
      .post(`/admin/clubs/${clubId}/reactivate`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(409);
  });

  it('lets a member leave a club, but not the president', async () => {
    const leaveClubId = await seedClub(prisma, seed, `${tag}-leave`, other.id);
    await request(http())
      .post(`/clubs/${leaveClubId}/members`)
      .set('Authorization', `Bearer ${otherToken}`)
      .send({ userId: newcomer.id, role: 'MANAGER' })
      .expect(201);

    await request(http())
      .delete(`/clubs/${leaveClubId}/membership`)
      .set('Authorization', `Bearer ${newcomerToken}`)
      .expect(204);

    const mine = await request(http())
      .get('/me/managed-clubs')
      .set('Authorization', `Bearer ${newcomerToken}`)
      .expect(200);
    expect(mine.body.find((c: { id: string }) => c.id === leaveClubId)).toBeUndefined();

    await request(http())
      .delete(`/clubs/${leaveClubId}/membership`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(409);
  });

  it('lists approved clubs the user manages, with their role', async () => {
    const managedId = await seedClub(prisma, seed, `${tag}-managed`, other.id);

    const res = await request(http())
      .get('/me/managed-clubs')
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(200);
    const entry = res.body.find((c: { id: string }) => c.id === managedId);
    expect(entry).toBeDefined();
    expect(entry.role).toBe('PRESIDENT');

    const applicantRes = await request(http())
      .get('/me/managed-clubs')
      .set('Authorization', `Bearer ${applicantToken}`)
      .expect(200);
    expect(applicantRes.body.find((c: { id: string }) => c.id === managedId)).toBeUndefined();
  });

  it("returns the viewer's role on club detail and representative names on the admin list", async () => {
    const detailId = await seedClub(prisma, seed, `${tag}-detail`, other.id);

    const president = await request(http())
      .get(`/clubs/${detailId}`)
      .set('Authorization', `Bearer ${otherToken}`)
      .expect(200);
    expect(president.body.myRole).toBe('PRESIDENT');

    // The admin is not a member of this club.
    const outsider = await request(http())
      .get(`/clubs/${detailId}`)
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);
    expect(outsider.body.myRole).toBeNull();

    const anonymous = await request(http()).get(`/clubs/${detailId}`).expect(200);
    expect(anonymous.body.myRole).toBeNull();

    const adminList = await request(http())
      .get('/admin/clubs')
      .set('Authorization', `Bearer ${adminToken}`)
      .expect(200);
    const row = adminList.body.find((c: { id: string }) => c.id === detailId);
    // createUser stores the key ("other") as first name and "Test" as last name.
    expect(row.representative).toEqual({ id: other.id, firstName: 'other', lastName: 'Test' });
  });
});
