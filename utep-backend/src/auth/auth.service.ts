import {
  BadRequestException,
  ConflictException,
  Injectable,
  Logger,
  ServiceUnavailableException,
  UnauthorizedException,
} from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import * as bcrypt from 'bcryptjs';
import { createHash, randomBytes } from 'crypto';
import { EmailCodePurpose, SystemRole } from '../../generated/prisma/client';
import { MailService } from '../mail/mail.service';
import { PrismaService } from '../prisma/prisma.service';
import { publicUserSelect } from '../users/users.service';
import {
  ForgotPasswordDto,
  LoginDto,
  RegisterDto,
  ResetPasswordDto,
} from './auth.schemas';
import {
  EmailCodesService,
  INVALID_CODE_MESSAGE,
  resendCooldownError,
} from './email-codes.service';
import { AccessTokenPayload } from './jwt.strategy';

const BCRYPT_ROUNDS = 12;
const REFRESH_TOKEN_TTL_MS = 30 * 24 * 60 * 60 * 1000; // 30 days

// Used to keep login timing similar when the user does not exist.
const DUMMY_HASH = bcrypt.hashSync('dummy-password-for-timing', BCRYPT_ROUNDS);

function sha256(value: string): string {
  return createHash('sha256').update(value).digest('hex');
}

@Injectable()
export class AuthService {
  private readonly logger = new Logger(AuthService.name);

  constructor(
    private readonly prisma: PrismaService,
    private readonly jwt: JwtService,
    private readonly emailCodes: EmailCodesService,
    private readonly mail: MailService,
  ) {}

  // Oturumlu kullanıcı için doğrulama kodu gönderir.
  async requestEmailVerification(userId: string): Promise<void> {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: { email: true, emailVerifiedAt: true },
    });
    if (!user || user.emailVerifiedAt) {
      return;
    }

    const code = await this.emailCodes.issue(userId, EmailCodePurpose.VERIFY_EMAIL);
    if (code === null) {
      throw resendCooldownError();
    }
    await this.sendCode(user.email, EmailCodePurpose.VERIFY_EMAIL, code, true);
  }

  async verifyEmail(userId: string, code: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: { emailVerifiedAt: true },
    });
    if (!user) {
      throw new UnauthorizedException();
    }
    if (!user.emailVerifiedAt) {
      await this.emailCodes.consume(userId, EmailCodePurpose.VERIFY_EMAIL, code);
      await this.prisma.user.update({
        where: { id: userId },
        data: { emailVerifiedAt: new Date() },
      });
    }
    return this.prisma.user.findUnique({ where: { id: userId }, select: publicUserSelect });
  }

  // Yanıt hesabın varlığına bakılmaksızın aynıdır. Yalnızca doğrulanmış adrese kod gönderilir:
  // doğrulanmamış bir adres başka birine ait olabilir ve oraya giden kod hesabı ele geçirtir.
  async requestPasswordReset(email: string): Promise<void> {
    const user = await this.prisma.user.findUnique({
      where: { email: email.toLowerCase() },
      select: { id: true, email: true, emailVerifiedAt: true },
    });
    if (!user || !user.emailVerifiedAt) {
      return;
    }

    const code = await this.emailCodes.issue(user.id, EmailCodePurpose.RESET_PASSWORD);
    if (code === null) {
      return;
    }
    await this.sendCode(user.email, EmailCodePurpose.RESET_PASSWORD, code, false);
  }

  async resetPassword(dto: ResetPasswordDto): Promise<void> {
    const user = await this.prisma.user.findUnique({
      where: { email: dto.email.toLowerCase() },
      select: { id: true, passwordHash: true, emailVerifiedAt: true },
    });
    if (!user || !user.emailVerifiedAt) {
      throw new BadRequestException(INVALID_CODE_MESSAGE);
    }

    // Kod önce tüketilir; böylece yeni şifrenin eski şifreyle aynı olup olmadığı kontrolü kod denemesi sayılır.
    await this.emailCodes.consume(user.id, EmailCodePurpose.RESET_PASSWORD, dto.code);
    if (await bcrypt.compare(dto.newPassword, user.passwordHash)) {
      throw new BadRequestException('Yeni şifre mevcut şifreyle aynı olamaz');
    }

    const passwordHash = await bcrypt.hash(dto.newPassword, BCRYPT_ROUNDS);
    await this.prisma.$transaction([
      this.prisma.user.update({ where: { id: user.id }, data: { passwordHash } }),
      // Şifre değişince tüm oturumlar kapatılır.
      this.prisma.refreshToken.updateMany({
        where: { userId: user.id, revokedAt: null },
        data: { revokedAt: new Date() },
      }),
    ]);
  }

  // Doğrulama isteği kullanıcının kendi ekranında yapıldığı için gönderim hatası kullanıcıya bildirilir.
  // Şifre sıfırlamada gönderim hatası yanıta yansıtılmaz (hesap varlığı sızmasın).
  private async sendCode(
    to: string,
    purpose: EmailCodePurpose,
    code: string,
    reportFailure: boolean,
  ): Promise<void> {
    try {
      await this.mail.sendEmailCode(to, purpose, code);
    } catch (error) {
      this.logger.error(`Email code delivery failed: ${(error as Error).message}`);
      if (reportFailure) {
        throw new ServiceUnavailableException('E-posta gönderilemedi, lütfen tekrar deneyin');
      }
    }
  }

  async register(dto: RegisterDto) {
    const department = await this.prisma.department.findUnique({
      where: { id: dto.departmentId },
      include: { faculty: true },
    });
    if (!department || department.faculty.universityId !== dto.universityId) {
      throw new BadRequestException(
        'Department does not belong to the given university',
      );
    }

    const email = dto.email.toLowerCase();
    const passwordHash = await bcrypt.hash(dto.password, BCRYPT_ROUNDS);

    let user;
    try {
      user = await this.prisma.user.create({
        data: {
          email,
          passwordHash,
          firstName: dto.firstName,
          lastName: dto.lastName,
          studentNumber: dto.studentNumber,
          universityId: dto.universityId,
          departmentId: dto.departmentId,
        },
        select: publicUserSelect,
      });
    } catch (error) {
      if ((error as { code?: string }).code === 'P2002') {
        throw new ConflictException(
          'Email or student number is already registered',
        );
      }
      throw error;
    }

    const tokens = await this.issueTokens(user.id, user.systemRole);
    return { user, ...tokens };
  }

  async login(dto: LoginDto) {
    const user = await this.prisma.user.findUnique({
      where: {
        universityId_studentNumber: {
          universityId: dto.universityId,
          studentNumber: dto.studentNumber,
        },
      },
    });

    const valid = await bcrypt.compare(
      dto.password,
      user?.passwordHash ?? DUMMY_HASH,
    );
    if (!user || !valid) {
      throw new UnauthorizedException('Invalid credentials');
    }

    const tokens = await this.issueTokens(user.id, user.systemRole);
    const { passwordHash: _omit, ...safeUser } = user;
    return { user: safeUser, ...tokens };
  }

  async refresh(refreshToken: string) {
    const stored = await this.prisma.refreshToken.findUnique({
      where: { tokenHash: sha256(refreshToken) },
      include: { user: { select: { id: true, systemRole: true } } },
    });

    if (!stored) {
      throw new UnauthorizedException('Invalid refresh token');
    }

    // Reuse of an already rotated token: treat as a leak and revoke all sessions.
    if (stored.revokedAt) {
      await this.prisma.refreshToken.updateMany({
        where: { userId: stored.userId, revokedAt: null },
        data: { revokedAt: new Date() },
      });
      throw new UnauthorizedException('Invalid refresh token');
    }

    if (stored.expiresAt.getTime() < Date.now()) {
      throw new UnauthorizedException('Refresh token expired');
    }

    await this.prisma.refreshToken.update({
      where: { id: stored.id },
      data: { revokedAt: new Date() },
    });

    return this.issueTokens(stored.user.id, stored.user.systemRole);
  }

  async logout(refreshToken: string): Promise<void> {
    await this.prisma.refreshToken.updateMany({
      where: { tokenHash: sha256(refreshToken), revokedAt: null },
      data: { revokedAt: new Date() },
    });
  }

  private async issueTokens(userId: string, role: SystemRole) {
    const payload: AccessTokenPayload = { sub: userId, role };
    const accessToken = await this.jwt.signAsync(payload);

    const refreshToken = randomBytes(32).toString('base64url');
    await this.prisma.refreshToken.create({
      data: {
        userId,
        tokenHash: sha256(refreshToken),
        expiresAt: new Date(Date.now() + REFRESH_TOKEN_TTL_MS),
      },
    });

    return { accessToken, refreshToken };
  }
}
