import {
  BadRequestException,
  ConflictException,
  Injectable,
} from '@nestjs/common';
import type { DecodedIdToken } from 'firebase-admin/auth';
import { PrismaService } from '../prisma/prisma.service';
import { CreateProfileDto } from './users.schemas';

export const publicUserSelect = {
  id: true,
  email: true,
  firstName: true,
  lastName: true,
  studentNumber: true,
  emailVerifiedAt: true,
  systemRole: true,
  universityId: true,
  departmentId: true,
  createdAt: true,
} as const;

@Injectable()
export class UsersService {
  constructor(private readonly prisma: PrismaService) {}

  findById(id: string) {
    return this.prisma.user.findUnique({
      where: { id },
      select: publicUserSelect,
    });
  }

  // Firebase'de hesabı olan, yerelde profili olmayan kullanıcı için profil oluşturur.
  async createFromFirebase(decoded: DecodedIdToken, dto: CreateProfileDto) {
    if (!decoded.email) {
      throw new BadRequestException('Firebase account has no email');
    }

    const department = await this.prisma.department.findUnique({
      where: { id: dto.departmentId },
      include: { faculty: true },
    });
    if (!department || department.faculty.universityId !== dto.universityId) {
      throw new BadRequestException(
        'Department does not belong to the given university',
      );
    }

    try {
      return await this.prisma.user.create({
        data: {
          firebaseUid: decoded.uid,
          email: decoded.email.toLowerCase(),
          emailVerifiedAt: decoded.email_verified === true ? new Date() : null,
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
          'Profile already exists or email/student number is taken',
        );
      }
      throw error;
    }
  }
}
