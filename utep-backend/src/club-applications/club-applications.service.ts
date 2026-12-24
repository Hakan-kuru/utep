import {
  BadRequestException,
  ConflictException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import {
  ClubApplicationStatus,
  ClubMemberRole,
  ClubStatus,
} from '../../generated/prisma/client';
import { PrismaService } from '../prisma/prisma.service';
import { CreateClubApplicationDto } from './club-applications.schemas';

export const clubApplicationSelect = {
  id: true,
  name: true,
  description: true,
  status: true,
  universityId: true,
  applicantId: true,
  representativeId: true,
  clubId: true,
  createdAt: true,
  reviewedAt: true,
} as const;

@Injectable()
export class ClubApplicationsService {
  constructor(private readonly prisma: PrismaService) {}

  // Herkes başvurabilir. Kulüp, admin onaylayana kadar açılmaz.
  async apply(applicantId: string, dto: CreateClubApplicationDto) {
    const applicant = await this.prisma.user.findUniqueOrThrow({
      where: { id: applicantId },
      select: { universityId: true },
    });

    const representativeId = dto.representativeId ?? applicantId;
    const representative = await this.prisma.user.findUnique({
      where: { id: representativeId },
      select: { universityId: true },
    });
    if (!representative) {
      throw new BadRequestException('Representative not found');
    }
    if (representative.universityId !== applicant.universityId) {
      throw new BadRequestException('Representative must belong to the same university');
    }

    return this.prisma.clubApplication.create({
      data: {
        name: dto.name,
        description: dto.description,
        universityId: applicant.universityId,
        applicantId,
        representativeId,
      },
      select: clubApplicationSelect,
    });
  }

  // Kullanıcının kendi başvuruları: kendisinin yaptığı veya temsilcisi olduğu.
  listMine(userId: string) {
    return this.prisma.clubApplication.findMany({
      where: { OR: [{ applicantId: userId }, { representativeId: userId }] },
      select: clubApplicationSelect,
      orderBy: { createdAt: 'desc' },
    });
  }

  listForAdmin(status?: ClubApplicationStatus) {
    return this.prisma.clubApplication.findMany({
      where: status ? { status } : {},
      orderBy: { createdAt: 'desc' },
      select: {
        ...clubApplicationSelect,
        representative: { select: { id: true, firstName: true, lastName: true } },
      },
    });
  }

  // PENDING → APPROVED. Tek transaction: kulüp açılır, temsilci PRESIDENT olur, başvuru kulübe bağlanır.
  async approve(applicationId: string) {
    await this.assertExists(applicationId);

    return this.prisma.$transaction(async (tx) => {
      // Koşullu güncelleme: aynı başvuru eşzamanlı iki istekle iki kez onaylanamaz.
      const claimed = await tx.clubApplication.updateMany({
        where: { id: applicationId, status: ClubApplicationStatus.PENDING },
        data: { status: ClubApplicationStatus.APPROVED, reviewedAt: new Date() },
      });
      if (claimed.count === 0) {
        throw new ConflictException('Club application is not pending');
      }

      const application = await tx.clubApplication.findUniqueOrThrow({
        where: { id: applicationId },
        select: { name: true, description: true, universityId: true, representativeId: true },
      });

      const club = await tx.club.create({
        data: {
          name: application.name,
          description: application.description,
          universityId: application.universityId,
          representativeId: application.representativeId,
          status: ClubStatus.APPROVED,
        },
        select: { id: true },
      });

      await tx.clubMember.create({
        data: {
          userId: application.representativeId,
          clubId: club.id,
          role: ClubMemberRole.PRESIDENT,
        },
      });

      return tx.clubApplication.update({
        where: { id: applicationId },
        data: { clubId: club.id },
        select: clubApplicationSelect,
      });
    });
  }

  // PENDING → REJECTED. Kulüp açılmaz; başvuru kaydı denetim için tutulur.
  async reject(applicationId: string) {
    await this.assertExists(applicationId);

    const result = await this.prisma.clubApplication.updateMany({
      where: { id: applicationId, status: ClubApplicationStatus.PENDING },
      data: { status: ClubApplicationStatus.REJECTED, reviewedAt: new Date() },
    });
    if (result.count === 0) {
      throw new ConflictException('Club application is not pending');
    }

    return this.prisma.clubApplication.findUniqueOrThrow({
      where: { id: applicationId },
      select: clubApplicationSelect,
    });
  }

  private async assertExists(applicationId: string): Promise<void> {
    const exists = await this.prisma.clubApplication.findUnique({
      where: { id: applicationId },
      select: { id: true },
    });
    if (!exists) {
      throw new NotFoundException('Club application not found');
    }
  }
}
