import { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import { App } from 'supertest/types';
import { AppModule } from '../src/app.module';
import { FirebaseAdminService } from '../src/firebase/firebase-admin.service';
import { PrismaService } from '../src/prisma/prisma.service';
import { fakeFirebase, fakeToken } from './firebase-fake';
import { cleanup, createUser, seedUniversity, Seed, TestUser } from './helpers';

describe('Firebase ID token auth and profile creation (e2e)', () => {
  let app: INestApplication<App>;
  let prisma: PrismaService;
  let seed: Seed;
  let otherSeed: Seed;
  const tag = `e2e-fb-${Date.now()}`;

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(FirebaseAdminService)
      .useValue(fakeFirebase)
      .compile();
    app = moduleRef.createNestApplication();
    await app.init();
    prisma = app.get(PrismaService);
    seed = await seedUniversity(prisma, tag);
    otherSeed = await seedUniversity(prisma, `${tag}-other`);
  });

  afterAll(async () => {
    await cleanup(prisma, tag);
    await app.close();
  });

  const me = (token?: string) => {
    const req = request(app.getHttpServer()).get('/users/me');
    return token ? req.set('Authorization', `Bearer ${token}`) : req;
  };

  it('accepts a token for a user already linked by firebaseUid', async () => {
    const user: TestUser = await createUser(prisma, seed, tag, 'linked');

    const res = await me(fakeToken(user.firebaseUid, user.email, false)).expect(200);
    expect(res.body.id).toBe(user.id);
    expect(res.body.email).toBe(user.email);
    expect(res.body).not.toHaveProperty('passwordHash');
  });

  it('links an unlinked user on first login only when Firebase verified the email', async () => {
    const user = await createUser(prisma, seed, tag, 'link');
    // createUser bir uid atar; bağlanmamış durumu test etmek için kaldırıyoruz.
    await prisma.user.update({ where: { id: user.id }, data: { firebaseUid: null } });

    await me(fakeToken(`${tag}-uid-link`, user.email, false)).expect(401);
    expect((await prisma.user.findUnique({ where: { id: user.id } }))?.firebaseUid).toBeNull();

    const res = await me(fakeToken(`${tag}-uid-link`, user.email, true)).expect(200);
    expect(res.body.id).toBe(user.id);
    expect((await prisma.user.findUnique({ where: { id: user.id } }))?.firebaseUid).toBe(`${tag}-uid-link`);
  });

  it('rejects a token with no matching local account', async () => {
    await me(fakeToken(`${tag}-uid-nobody`, `nobody-${tag}@example.com`, true)).expect(401);
  });

  it('rejects an invalid or missing token', async () => {
    await me('garbage').expect(401);
    await me().expect(401);
  });

  describe('POST /users/me (profile creation after Firebase sign-up)', () => {
    const create = (token: string | undefined, body: Record<string, unknown>) => {
      const req = request(app.getHttpServer()).post('/users/me').send(body);
      return token ? req.set('Authorization', `Bearer ${token}`) : req;
    };
    const profile = (universityId: string, departmentId: string) => ({
      universityId,
      departmentId,
      firstName: 'Yeni',
      lastName: 'Kullanici',
      studentNumber: `${tag}-new`,
    });

    it('creates the local profile from the verified Firebase identity', async () => {
      const email = `${tag}-new@example.com`;
      const res = await create(
        fakeToken(`${tag}-uid-new`, email, true),
        profile(seed.universityId, seed.departmentId),
      ).expect(201);
      expect(res.body.email).toBe(email);
      expect(res.body.emailVerifiedAt).not.toBeNull();

      await me(fakeToken(`${tag}-uid-new`, email, true)).expect(200);
    });

    it('rejects a department that belongs to another university', async () => {
      await create(
        fakeToken(`${tag}-uid-mismatch`, `${tag}-mismatch@example.com`, true),
        profile(seed.universityId, otherSeed.departmentId),
      ).expect(400);
    });

    it('rejects a second profile for the same Firebase account', async () => {
      await create(
        fakeToken(`${tag}-uid-new`, `${tag}-new@example.com`, true),
        { ...profile(seed.universityId, seed.departmentId), studentNumber: `${tag}-new-2` },
      ).expect(409);
    });

    it('requires a Firebase token', async () => {
      await create(undefined, profile(seed.universityId, seed.departmentId)).expect(401);
    });
  });
});
