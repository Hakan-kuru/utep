import { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import { App } from 'supertest/types';
import { AppModule } from '../src/app.module';
import { MailService } from '../src/mail/mail.service';
import { PrismaService } from '../src/prisma/prisma.service';
import { cleanup, createUser, loginAs, PASSWORD, seedUniversity, Seed, TestUser } from './helpers';

describe('Email verification & password reset (e2e)', () => {
  let app: INestApplication<App>;
  let prisma: PrismaService;
  let mailSpy: jest.SpyInstance;
  let seed: Seed;
  const tag = `e2e-mail-${Date.now()}`;

  // Gönderilen son kodu, mail gönderim çağrısının argümanından alır.
  const lastCode = (): string => mailSpy.mock.calls.at(-1)?.[2] as string;
  const sentCount = (): number => mailSpy.mock.calls.length;

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] }).compile();
    app = moduleRef.createNestApplication();
    await app.init();
    prisma = app.get(PrismaService);
    seed = await seedUniversity(prisma, tag);
    mailSpy = jest.spyOn(MailService.prototype, 'sendEmailCode').mockResolvedValue(undefined);
  });

  afterAll(async () => {
    mailSpy.mockRestore();
    await cleanup(prisma, tag);
    await app.close();
  });

  beforeEach(() => {
    mailSpy.mockClear();
  });

  // Testlerde kullanıcı e-posta doğrulamasını ayrıca kurmak için yardımcı.
  async function markVerified(user: TestUser): Promise<void> {
    await prisma.user.update({ where: { id: user.id }, data: { emailVerifiedAt: new Date() } });
  }

  async function loginBody(user: TestUser, password: string) {
    return request(app.getHttpServer())
      .post('/auth/login')
      .send({ universityId: user.universityId, studentNumber: user.studentNumber, password });
  }

  it('sends a 6-digit verification code and marks the email verified on a correct code', async () => {
    const user = await createUser(prisma, seed, tag, 'verify');
    const token = await loginAs(app, user);

    await request(app.getHttpServer())
      .post('/auth/email/verification/request')
      .set('Authorization', `Bearer ${token}`)
      .expect(204);
    expect(sentCount()).toBe(1);
    expect(lastCode()).toMatch(/^\d{6}$/);

    await request(app.getHttpServer())
      .post('/auth/email/verification/confirm')
      .set('Authorization', `Bearer ${token}`)
      .send({ code: '000000' === lastCode() ? '111111' : '000000' })
      .expect(400);

    const res = await request(app.getHttpServer())
      .post('/auth/email/verification/confirm')
      .set('Authorization', `Bearer ${token}`)
      .send({ code: lastCode() })
      .expect(200);
    expect(res.body.emailVerifiedAt).not.toBeNull();

    // Doğrulanmış hesapta yeni istek kod göndermez.
    await request(app.getHttpServer())
      .post('/auth/email/verification/request')
      .set('Authorization', `Bearer ${token}`)
      .expect(204);
    expect(sentCount()).toBe(1);
  });

  it('enforces a one-minute cooldown on verification code requests', async () => {
    const user = await createUser(prisma, seed, tag, 'cooldown');
    const token = await loginAs(app, user);

    await request(app.getHttpServer())
      .post('/auth/email/verification/request')
      .set('Authorization', `Bearer ${token}`)
      .expect(204);
    await request(app.getHttpServer())
      .post('/auth/email/verification/request')
      .set('Authorization', `Bearer ${token}`)
      .expect(429);
    expect(sentCount()).toBe(1);
  });

  it('locks a code after five wrong attempts', async () => {
    const user = await createUser(prisma, seed, tag, 'attempts');
    const token = await loginAs(app, user);
    await request(app.getHttpServer())
      .post('/auth/email/verification/request')
      .set('Authorization', `Bearer ${token}`)
      .expect(204);
    const correct = lastCode();
    const wrong = correct === '000000' ? '111111' : '000000';

    for (let i = 0; i < 5; i++) {
      await request(app.getHttpServer())
        .post('/auth/email/verification/confirm')
        .set('Authorization', `Bearer ${token}`)
        .send({ code: wrong })
        .expect(400);
    }
    await request(app.getHttpServer())
      .post('/auth/email/verification/confirm')
      .set('Authorization', `Bearer ${token}`)
      .send({ code: correct })
      .expect(400);
  });

  it('does not send a reset code to an unverified email and gives the same response', async () => {
    const user = await createUser(prisma, seed, tag, 'unverified-reset');
    await request(app.getHttpServer())
      .post('/auth/password/forgot')
      .send({ email: `${tag}-unverified-reset@example.com` })
      .expect(204);
    expect(sentCount()).toBe(0);

    await request(app.getHttpServer())
      .post('/auth/password/forgot')
      .send({ email: `nobody-${tag}@example.com` })
      .expect(204);
    expect(sentCount()).toBe(0);
  });

  it('resets the password with a valid code and revokes existing sessions', async () => {
    const user = await createUser(prisma, seed, tag, 'reset');
    await markVerified(user);
    const session = await loginBody(user, PASSWORD);
    const oldRefresh = session.body.refreshToken as string;

    await request(app.getHttpServer())
      .post('/auth/password/forgot')
      .send({ email: `${tag}-reset@example.com` })
      .expect(204);
    expect(sentCount()).toBe(1);

    const newPassword = 'Yeni12345';
    await request(app.getHttpServer())
      .post('/auth/password/reset')
      .send({ email: `${tag}-reset@example.com`, code: lastCode(), newPassword })
      .expect(204);

    await loginBody(user, PASSWORD).then((r) => expect(r.status).toBe(401));
    await loginBody(user, newPassword).then((r) => expect(r.status).toBe(200));
    await request(app.getHttpServer())
      .post('/auth/refresh')
      .send({ refreshToken: oldRefresh })
      .expect(401);
  });

  it('rejects a new password equal to the current one and an expired code', async () => {
    const user = await createUser(prisma, seed, tag, 'same-pw');
    await markVerified(user);
    await request(app.getHttpServer())
      .post('/auth/password/forgot')
      .send({ email: `${tag}-same-pw@example.com` })
      .expect(204);

    await request(app.getHttpServer())
      .post('/auth/password/reset')
      .send({ email: `${tag}-same-pw@example.com`, code: lastCode(), newPassword: PASSWORD })
      .expect(400);

    // Aynı kod ikinci kez kullanılamaz.
    await request(app.getHttpServer())
      .post('/auth/password/reset')
      .send({ email: `${tag}-same-pw@example.com`, code: lastCode(), newPassword: 'Yeni12345' })
      .expect(400);

    const expired = await createUser(prisma, seed, tag, 'expired');
    await markVerified(expired);
    await request(app.getHttpServer())
      .post('/auth/password/forgot')
      .send({ email: `${tag}-expired@example.com` })
      .expect(204);
    await prisma.emailCode.updateMany({
      where: { userId: expired.id },
      data: { expiresAt: new Date(Date.now() - 1000) },
    });
    await request(app.getHttpServer())
      .post('/auth/password/reset')
      .send({ email: `${tag}-expired@example.com`, code: lastCode(), newPassword: 'Yeni12345' })
      .expect(400);
  });
});
