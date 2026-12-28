import {
  BadRequestException,
  HttpException,
  HttpStatus,
  Injectable,
} from '@nestjs/common';
import { createHash, randomInt, timingSafeEqual } from 'crypto';
import { EmailCodePurpose } from '../../generated/prisma/client';
import { PrismaService } from '../prisma/prisma.service';

export const EMAIL_CODE_TTL_MS = 10 * 60 * 1000; // 10 dakika
export const EMAIL_CODE_MAX_ATTEMPTS = 5;
export const EMAIL_CODE_RESEND_COOLDOWN_MS = 60 * 1000;

export const INVALID_CODE_MESSAGE = 'Kod geçersiz veya süresi dolmuş';

function hashCode(userId: string, purpose: EmailCodePurpose, code: string): string {
  return createHash('sha256').update(`${purpose}:${userId}:${code}`).digest('hex');
}

// Kod üretme, saklama ve tüketme. E-posta gönderimi çağıran servise aittir.
@Injectable()
export class EmailCodesService {
  constructor(private readonly prisma: PrismaService) {}

  // Yeni kod üretir; aynı amaçtaki önceki açık kodlar geçersiz olur.
  // Bekleme süresi içindeyse null döner ve kod üretilmez.
  async issue(userId: string, purpose: EmailCodePurpose): Promise<string | null> {
    const latest = await this.prisma.emailCode.findFirst({
      where: { userId, purpose, consumedAt: null },
      orderBy: { createdAt: 'desc' },
    });
    if (latest && Date.now() - latest.createdAt.getTime() < EMAIL_CODE_RESEND_COOLDOWN_MS) {
      return null;
    }

    const code = randomInt(0, 1_000_000).toString().padStart(6, '0');
    await this.prisma.$transaction([
      this.prisma.emailCode.updateMany({
        where: { userId, purpose, consumedAt: null },
        data: { consumedAt: new Date() },
      }),
      this.prisma.emailCode.create({
        data: {
          userId,
          purpose,
          codeHash: hashCode(userId, purpose, code),
          expiresAt: new Date(Date.now() + EMAIL_CODE_TTL_MS),
        },
      }),
    ]);
    return code;
  }

  // Kodu doğrular ve tüketir. Yanlış denemeler sayılır; sınıra ulaşan kod geçersiz olur.
  async consume(userId: string, purpose: EmailCodePurpose, code: string): Promise<void> {
    const record = await this.prisma.emailCode.findFirst({
      where: { userId, purpose, consumedAt: null },
      orderBy: { createdAt: 'desc' },
    });
    if (!record || record.expiresAt.getTime() < Date.now() || record.attempts >= EMAIL_CODE_MAX_ATTEMPTS) {
      if (record && record.attempts >= EMAIL_CODE_MAX_ATTEMPTS) {
        await this.prisma.emailCode.update({ where: { id: record.id }, data: { consumedAt: new Date() } });
      }
      throw new BadRequestException(INVALID_CODE_MESSAGE);
    }

    const expected = Buffer.from(record.codeHash, 'hex');
    const actual = Buffer.from(hashCode(userId, purpose, code), 'hex');
    if (expected.length === actual.length && timingSafeEqual(expected, actual)) {
      await this.prisma.emailCode.update({ where: { id: record.id }, data: { consumedAt: new Date() } });
      return;
    }

    const attempts = record.attempts + 1;
    await this.prisma.emailCode.update({
      where: { id: record.id },
      data: {
        attempts,
        consumedAt: attempts >= EMAIL_CODE_MAX_ATTEMPTS ? new Date() : null,
      },
    });
    throw new BadRequestException(INVALID_CODE_MESSAGE);
  }
}

export function resendCooldownError(): HttpException {
  return new HttpException(
    'Lütfen bir dakika sonra tekrar deneyin',
    HttpStatus.TOO_MANY_REQUESTS,
  );
}
