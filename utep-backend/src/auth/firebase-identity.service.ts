import { Injectable } from '@nestjs/common';
import { DecodedIdToken } from 'firebase-admin/auth';
import { PrismaService } from '../prisma/prisma.service';
import { FirebaseAdminService } from '../firebase/firebase-admin.service';

export interface ResolvedUser {
  id: string;
  systemRole: 'USER' | 'ADMIN';
}

// Firebase ID token doğrulama ve yerel kullanıcı eşleme. Guard'lar bu servisi kullanır.
@Injectable()
export class FirebaseIdentityService {
  constructor(
    private readonly firebase: FirebaseAdminService,
    private readonly prisma: PrismaService,
  ) {}

  // Geçersiz ya da eksik token için null döner.
  async verify(authorization: string | undefined): Promise<DecodedIdToken | null> {
    if (!authorization?.startsWith('Bearer ')) {
      return null;
    }
    try {
      return await this.firebase.verifyIdToken(authorization.slice(7));
    } catch {
      return null;
    }
  }

  // Token'a ait yerel kullanıcıyı bulur. Yoksa, Firebase e-postayı doğrulamışsa e-posta ile bağlar.
  async resolveUser(decoded: DecodedIdToken): Promise<ResolvedUser | null> {
    const select = { id: true, systemRole: true, emailVerifiedAt: true } as const;
    const byUid = await this.prisma.user.findUnique({
      where: { firebaseUid: decoded.uid },
      select,
    });
    if (byUid) {
      return this.syncVerified(byUid, decoded);
    }

    // Doğrulanmamış adres başkasına ait olabilir; yalnızca Firebase doğrulamışsa bağlanır.
    if (!decoded.email || decoded.email_verified !== true) {
      return null;
    }
    const byEmail = await this.prisma.user.findFirst({
      where: { email: decoded.email.toLowerCase(), firebaseUid: null },
      select,
    });
    if (!byEmail) {
      return null;
    }
    const linked = await this.prisma.user.update({
      where: { id: byEmail.id },
      data: { firebaseUid: decoded.uid, emailVerifiedAt: byEmail.emailVerifiedAt ?? new Date() },
      select,
    });
    return { id: linked.id, systemRole: linked.systemRole };
  }

  // Firebase tarafında doğrulanan e-posta, yerel kayda da yansır.
  private async syncVerified(
    user: { id: string; systemRole: 'USER' | 'ADMIN'; emailVerifiedAt: Date | null },
    decoded: DecodedIdToken,
  ): Promise<ResolvedUser> {
    if (decoded.email_verified === true && !user.emailVerifiedAt) {
      await this.prisma.user.update({
        where: { id: user.id },
        data: { emailVerifiedAt: new Date() },
      });
    }
    return { id: user.id, systemRole: user.systemRole };
  }
}
