import {
  BadRequestException,
  ConflictException,
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import {
  ClubMemberRole,
  ClubStatus,
  SystemRole,
} from '../../generated/prisma/client';
import { PrismaService } from '../prisma/prisma.service';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { ClubAccessService, MANAGER_ROLES } from './club-access.service';
import { AddMemberDto, UpdateClubDto } from './clubs.schemas';

const memberSelect = {
  id: true,
  role: true,
  joinedAt: true,
  user: {
    select: { id: true, firstName: true, lastName: true, studentNumber: true },
  },
} as const;

const clubSelect = {
  id: true,
  name: true,
  description: true,
  status: true,
  universityId: true,
  representativeId: true,
  createdAt: true,
} as const;

const publicClubSelect = {
  id: true,
  name: true,
  description: true,
  universityId: true,
  createdAt: true,
} as const;

function isUniqueViolation(error: unknown): boolean {
  return (error as { code?: string }).code === 'P2002';
}

@Injectable()
export class ClubsService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly access: ClubAccessService,
  ) {}

  // Kulüp açılışı kulüp başvurusu üzerinden yapılır (ClubApplicationsService.approve).
  listApproved() {
    return this.prisma.club.findMany({
      where: { status: ClubStatus.APPROVED },
      select: publicClubSelect,
      orderBy: { name: 'asc' },
    });
  }

  // Non-approved clubs are visible only to their representative and to admins.
  // `myRole` is the viewer's active membership role, or null when the viewer is
  // anonymous or not a member.
  async findOne(clubId: string, viewer: AuthUser | null) {
    const club = await this.prisma.club.findUnique({
      where: { id: clubId },
      select: clubSelect,
    });
    if (!club) {
      throw new NotFoundException('Club not found');
    }
    if (club.status !== ClubStatus.APPROVED) {
      const canSee =
        viewer !== null &&
        (viewer.systemRole === SystemRole.ADMIN || viewer.id === club.representativeId);
      if (!canSee) {
        throw new NotFoundException('Club not found');
      }
    }
    const myRole = viewer ? await this.access.getActiveRole(viewer.id, clubId) : null;
    return { ...club, myRole };
  }

  async follow(userId: string, clubId: string): Promise<void> {
    await this.assertApproved(clubId);
    try {
      await this.prisma.follow.create({ data: { userId, clubId } });
    } catch (error) {
      if (!isUniqueViolation(error)) {
        throw error;
      }
      // Already following: treat as success.
    }
  }

  async unfollow(userId: string, clubId: string): Promise<void> {
    await this.prisma.follow.deleteMany({ where: { userId, clubId } });
  }

  async followedClubs(userId: string) {
    const follows = await this.prisma.follow.findMany({
      where: { userId },
      orderBy: { createdAt: 'desc' },
      select: { club: { select: publicClubSelect } },
    });
    return follows.map((f) => f.club);
  }

  // Approved clubs where the user currently holds a manager role, with that role.
  async managedClubs(userId: string) {
    const memberships = await this.prisma.clubMember.findMany({
      where: {
        userId,
        leftAt: null,
        role: { in: MANAGER_ROLES },
        club: { status: ClubStatus.APPROVED },
      },
      orderBy: { joinedAt: 'asc' },
      select: { role: true, club: { select: publicClubSelect } },
    });
    return memberships.map((m) => ({ ...m.club, role: m.role }));
  }

  async addMember(actorId: string, clubId: string, dto: AddMemberDto) {
    const actorRole = await this.access.getActiveRole(actorId, clubId);
    if (
      actorRole !== ClubMemberRole.PRESIDENT &&
      actorRole !== ClubMemberRole.VICE_PRESIDENT
    ) {
      throw new ForbiddenException(
        'Only the president or vice president can manage members',
      );
    }
    if (dto.role === ClubMemberRole.VICE_PRESIDENT && actorRole !== ClubMemberRole.PRESIDENT) {
      throw new ForbiddenException('Only the president can assign vice presidents');
    }
    // A vice president's role changes only through a presidency transfer or club closure.
    if (dto.userId === actorId && actorRole === ClubMemberRole.VICE_PRESIDENT) {
      throw new ForbiddenException('A vice president cannot change their own role');
    }

    return this.setMembership(clubId, dto);
  }

  // Active roster of an approved club. Any manager role may view it.
  async listMembers(actorId: string, clubId: string) {
    await this.assertApproved(clubId);
    await this.access.assertManager(actorId, clubId);
    return this.prisma.clubMember.findMany({
      where: { clubId, leftAt: null },
      orderBy: { joinedAt: 'asc' },
      select: memberSelect,
    });
  }

  // Users of the club's university matching the query, with their active role in this club.
  // Only the president and vice president search, because they are the ones who assign roles.
  async findMemberCandidates(actorId: string, clubId: string, q: string) {
    const club = await this.assertApproved(clubId);
    const actorRole = await this.access.getActiveRole(actorId, clubId);
    if (
      actorRole !== ClubMemberRole.PRESIDENT &&
      actorRole !== ClubMemberRole.VICE_PRESIDENT
    ) {
      throw new ForbiddenException('Only the president or vice president can search members');
    }

    const users = await this.prisma.user.findMany({
      where: {
        universityId: club.universityId,
        // A vice president cannot change their own role, so they are never offered to themselves.
        NOT: { id: actorId },
        OR: [
          { firstName: { contains: q, mode: 'insensitive' } },
          { lastName: { contains: q, mode: 'insensitive' } },
          { studentNumber: q },
        ],
      },
      orderBy: { firstName: 'asc' },
      take: 20,
      select: {
        id: true,
        firstName: true,
        lastName: true,
        studentNumber: true,
        clubMemberships: {
          where: { clubId, leftAt: null },
          select: { role: true },
          take: 1,
        },
      },
    });
    return users.map((user) => ({
      id: user.id,
      firstName: user.firstName,
      lastName: user.lastName,
      studentNumber: user.studentNumber,
      clubRole: user.clubMemberships[0]?.role ?? null,
    }));
  }

  // Global admin: assigns VICE_PRESIDENT or MANAGER. The presidency only changes
  // through the transfer flow.
  adminSetMember(clubId: string, dto: AddMemberDto) {
    return this.setMembership(clubId, dto);
  }

  async updateInfo(actorId: string, clubId: string, dto: UpdateClubDto) {
    const role = await this.access.getActiveRole(actorId, clubId);
    if (role !== ClubMemberRole.PRESIDENT && role !== ClubMemberRole.VICE_PRESIDENT) {
      throw new ForbiddenException('Only the president or vice president can edit the club');
    }
    await this.assertApproved(clubId);
    return this.prisma.club.update({
      where: { id: clubId },
      data: {
        ...(dto.name !== undefined ? { name: dto.name } : {}),
        ...(dto.description !== undefined ? { description: dto.description } : {}),
      },
      select: publicClubSelect,
    });
  }

  private async setMembership(clubId: string, dto: AddMemberDto) {
    const club = await this.assertApproved(clubId);
    const target = await this.prisma.user.findUnique({
      where: { id: dto.userId },
      select: { universityId: true },
    });
    if (!target) {
      throw new NotFoundException('User not found');
    }
    if (target.universityId !== club.universityId) {
      throw new BadRequestException('User must belong to the club’s university');
    }
    // The presidency changes only through the transfer flow, never by reassigning the president.
    const targetRole = await this.access.getActiveRole(dto.userId, clubId);
    if (targetRole === ClubMemberRole.PRESIDENT) {
      throw new ConflictException('The president’s role can only change through a presidency transfer');
    }

    // Membership history: close the current record, then open a new one.
    return this.prisma.$transaction(async (tx) => {
      await tx.clubMember.updateMany({
        where: { userId: dto.userId, clubId, leftAt: null },
        data: { leftAt: new Date() },
      });
      return tx.clubMember.create({
        data: { userId: dto.userId, clubId, role: dto.role },
        select: { id: true, userId: true, clubId: true, role: true, joinedAt: true },
      });
    });
  }

  adminRemoveMember(clubId: string, targetUserId: string) {
    return this.closeMembership(clubId, targetUserId);
  }

  async removeMember(actorId: string, clubId: string, targetUserId: string): Promise<void> {
    const actorRole = await this.access.getActiveRole(actorId, clubId);
    if (
      actorRole !== ClubMemberRole.PRESIDENT &&
      actorRole !== ClubMemberRole.VICE_PRESIDENT
    ) {
      throw new ForbiddenException(
        'Only the president or vice president can manage members',
      );
    }

    const targetRole = await this.access.getActiveRole(targetUserId, clubId);
    if (!targetRole) {
      throw new NotFoundException('Active membership not found');
    }
    if (targetRole === ClubMemberRole.PRESIDENT) {
      throw new BadRequestException('The club president cannot be removed');
    }
    if (targetRole === ClubMemberRole.VICE_PRESIDENT && actorRole !== ClubMemberRole.PRESIDENT) {
      throw new ForbiddenException('Only the president can remove vice presidents');
    }

    await this.closeMembership(clubId, targetUserId);
  }

  private async closeMembership(clubId: string, targetUserId: string): Promise<void> {
    const targetRole = await this.access.getActiveRole(targetUserId, clubId);
    if (!targetRole) {
      throw new NotFoundException('Active membership not found');
    }
    if (targetRole === ClubMemberRole.PRESIDENT) {
      throw new BadRequestException('The club president cannot be removed');
    }
    await this.prisma.clubMember.updateMany({
      where: { userId: targetUserId, clubId, leftAt: null },
      data: { leftAt: new Date() },
    });
  }

  // The user ends their own membership. The president cannot leave until the
  // presidency has been transferred (see the presidency transfer flow).
  async leave(userId: string, clubId: string): Promise<void> {
    const role = await this.access.getActiveRole(userId, clubId);
    if (!role) {
      throw new NotFoundException('Active membership not found');
    }
    if (role === ClubMemberRole.PRESIDENT) {
      throw new ConflictException('The president must transfer the presidency before leaving');
    }
    await this.prisma.clubMember.updateMany({
      where: { userId, clubId, leftAt: null },
      data: { leftAt: new Date() },
    });
  }

  private async assertApproved(clubId: string) {
    const club = await this.prisma.club.findUnique({
      where: { id: clubId },
      select: { status: true, universityId: true },
    });
    if (!club || club.status !== ClubStatus.APPROVED) {
      throw new NotFoundException('Club not found');
    }
    return club;
  }
}
