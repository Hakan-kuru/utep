import {
  Body,
  Controller,
  Delete,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  ParseUUIDPipe,
  Post,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiTags } from '@nestjs/swagger';
import { ApiZodBody, ApiZodQuery } from '../common/swagger';
import { SystemRole } from '../../generated/prisma/client';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { RolesGuard } from '../auth/guards/roles.guard';
import { Roles } from '../auth/decorators/roles.decorator';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { PresidencyService } from '../clubs/presidency.service';
import { ClubsService } from '../clubs/clubs.service';
import { AddMemberDto } from '../clubs/clubs.schemas';
import { EventsService } from '../events/events.service';
import { AdminService } from './admin.service';
import {
  CreateDepartmentDto,
  CreateClubDto,
  CreateFacultyDto,
  SearchUsersQueryDto,
  CreateUniversityDto,
  ListClubApplicationsQueryDto,
  ListClubsQueryDto,
} from './admin.schemas';
import { ClubApplicationsService } from '../club-applications/club-applications.service';

@ApiTags('admin')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard, RolesGuard)
@Roles(SystemRole.ADMIN)
@Controller('admin')
export class AdminController {
  constructor(
    private readonly admin: AdminService,
    private readonly applications: ClubApplicationsService,
    private readonly presidency: PresidencyService,
    private readonly clubs: ClubsService,
    private readonly events: EventsService,
  ) {}

  @Post('universities')
  @ApiZodBody(CreateUniversityDto)
  createUniversity(@Body() body: CreateUniversityDto) {
    return this.admin.createUniversity(body.name);
  }

  @Post('universities/:universityId/faculties')
  @ApiZodBody(CreateFacultyDto)
  createFaculty(
    @Param('universityId', ParseUUIDPipe) universityId: string,
    @Body() body: CreateFacultyDto,
  ) {
    return this.admin.createFaculty(universityId, body.name);
  }

  @Post('faculties/:facultyId/departments')
  @ApiZodBody(CreateDepartmentDto)
  createDepartment(
    @Param('facultyId', ParseUUIDPipe) facultyId: string,
    @Body() body: CreateDepartmentDto,
  ) {
    return this.admin.createDepartment(facultyId, body.name);
  }

  @Get('users')
  @ApiZodQuery(SearchUsersQueryDto)
  searchUsers(@Query() query: SearchUsersQueryDto) {
    return this.admin.searchUsers(query.q);
  }

  @Post('clubs')
  @HttpCode(HttpStatus.CREATED)
  @ApiZodBody(CreateClubDto)
  createClub(@Body() body: CreateClubDto) {
    return this.admin.createClub(body);
  }

  @Get('clubs')
  @ApiZodQuery(ListClubsQueryDto)
  listClubs(@Query() query: ListClubsQueryDto) {
    return this.admin.listClubs(query.status);
  }

  @Get('club-applications')
  @ApiZodQuery(ListClubApplicationsQueryDto)
  listClubApplications(@Query() query: ListClubApplicationsQueryDto) {
    return this.applications.listForAdmin(query.status);
  }

  // Onay: kulüp açılır, başvuran PRESIDENT olur.
  @Post('club-applications/:applicationId/approve')
  approveClubApplication(@Param('applicationId', ParseUUIDPipe) applicationId: string) {
    return this.applications.approve(applicationId);
  }

  @Post('club-applications/:applicationId/reject')
  rejectClubApplication(@Param('applicationId', ParseUUIDPipe) applicationId: string) {
    return this.applications.reject(applicationId);
  }

  @Post('clubs/:clubId/suspend')
  @HttpCode(HttpStatus.OK)
  suspendClub(@Param('clubId', ParseUUIDPipe) clubId: string) {
    return this.admin.suspendClub(clubId);
  }

  @Post('clubs/:clubId/reactivate')
  @HttpCode(HttpStatus.OK)
  reactivateClub(@Param('clubId', ParseUUIDPipe) clubId: string) {
    return this.admin.reactivateClub(clubId);
  }

  @Get('presidency-transfers')
  pendingPresidencyTransfers() {
    return this.presidency.listPending();
  }

  @Post('presidency-transfers/:transferId/approve')
  @HttpCode(HttpStatus.OK)
  approvePresidencyTransfer(
    @CurrentUser() user: AuthUser,
    @Param('transferId', ParseUUIDPipe) transferId: string,
  ) {
    return this.presidency.approve(user.id, transferId);
  }

  @Post('presidency-transfers/:transferId/reject')
  @HttpCode(HttpStatus.OK)
  rejectPresidencyTransfer(
    @CurrentUser() user: AuthUser,
    @Param('transferId', ParseUUIDPipe) transferId: string,
  ) {
    return this.presidency.reject(user.id, transferId);
  }

  @Post('events/:eventId/cancel')
  @HttpCode(HttpStatus.OK)
  cancelEvent(
    @CurrentUser() user: AuthUser,
    @Param('eventId', ParseUUIDPipe) eventId: string,
  ) {
    return this.events.adminCancel(user.id, eventId);
  }

  @Post('clubs/:clubId/members')
  @HttpCode(HttpStatus.CREATED)
  @ApiZodBody(AddMemberDto)
  setClubMember(
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Body() body: AddMemberDto,
  ) {
    return this.clubs.adminSetMember(clubId, body);
  }

  @Delete('clubs/:clubId/members/:userId')
  @HttpCode(HttpStatus.NO_CONTENT)
  removeClubMember(
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Param('userId', ParseUUIDPipe) userId: string,
  ) {
    return this.clubs.adminRemoveMember(clubId, userId);
  }
}
