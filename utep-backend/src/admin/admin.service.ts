import {
  ConflictException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { ClubStatus } from '../../generated/prisma/client';
import { PrismaService } from '../prisma/prisma.service';

function isUniqueViolation(error: unknown): boolean {
  return (error as { code?: string }).code === 'P2002';
}

@Injectable()
export class AdminService {
  constructor(private readonly prisma: PrismaService) {}

  async createUniversity(name: string) {
    try {
      return await this.prisma.university.create({ data: { name } });
    } catch (error) {
      if (isUniqueViolation(error)) {
        throw new ConflictException('University already exists');
      }
      throw error;
    }
  }

  async createFaculty(universityId: string, name: string) {
    const university = await this.prisma.university.findUnique({
      where: { id: universityId },
      select: { id: true },
    });
    if (!university) {
      throw new NotFoundException('University not found');
    }
    try {
      return await this.prisma.faculty.create({
        data: { name, universityId },
      });
    } catch (error) {
      if (isUniqueViolation(error)) {
        throw new ConflictException('Faculty already exists in this university');
      }
      throw error;
    }
  }

  async createDepartment(facultyId: string, name: string) {
    const faculty = await this.prisma.faculty.findUnique({
      where: { id: facultyId },
      select: { id: true },
    });
    if (!faculty) {
      throw new NotFoundException('Faculty not found');
    }
    try {
      return await this.prisma.department.create({
        data: { name, facultyId },
      });
    } catch (error) {
      if (isUniqueViolation(error)) {
        throw new ConflictException('Department already exists in this faculty');
      }
      throw error;
    }
  }

  listClubs(status?: ClubStatus) {
    return this.prisma.club.findMany({
      where: status ? { status } : {},
      orderBy: { createdAt: 'desc' },
      select: {
        id: true,
        name: true,
        description: true,
        status: true,
        universityId: true,
        representativeId: true,
        createdAt: true,
        representative: { select: { id: true, firstName: true, lastName: true } },
      },
    });
  }

  // APPROVED → SUSPENDED.
  async suspendClub(clubId: string) {
    await this.findClubInStatus(clubId, [ClubStatus.APPROVED]);
    return this.prisma.club.update({
      where: { id: clubId },
      data: { status: ClubStatus.SUSPENDED },
      select: { id: true, status: true },
    });
  }

  // SUSPENDED → APPROVED. Yeni kulüp açmaz; mevcut kulüp yeniden etkinleşir.
  async reactivateClub(clubId: string) {
    await this.findClubInStatus(clubId, [ClubStatus.SUSPENDED]);
    return this.prisma.club.update({
      where: { id: clubId },
      data: { status: ClubStatus.APPROVED },
      select: { id: true, status: true },
    });
  }

  private async findClubInStatus(clubId: string, allowed: ClubStatus[]) {
    const club = await this.prisma.club.findUnique({
      where: { id: clubId },
      select: { status: true, representativeId: true },
    });
    if (!club) {
      throw new NotFoundException('Club not found');
    }
    if (!allowed.includes(club.status)) {
      throw new ConflictException(`Club is ${club.status}; this action is not allowed`);
    }
    return club;
  }
}
