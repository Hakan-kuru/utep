import {
  Body,
  Controller,
  Delete,
  Get,
  Patch,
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
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { OptionalFirebaseGuard } from '../common/optional-firebase.guard';
import { ClubsService } from './clubs.service';
import { AddMemberDto, MemberCandidatesQueryDto, UpdateClubDto } from './clubs.schemas';

@ApiTags('clubs')
@Controller()
export class ClubsController {
  constructor(private readonly clubs: ClubsService) {}

  @Get('clubs')
  list() {
    return this.clubs.listApproved();
  }

  @Get('clubs/:clubId')
  @UseGuards(OptionalFirebaseGuard)
  findOne(
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @CurrentUser() user: AuthUser | null,
  ) {
    return this.clubs.findOne(clubId, user);
  }

  @Patch('clubs/:clubId')
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  @ApiZodBody(UpdateClubDto)
  updateInfo(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Body() body: UpdateClubDto,
  ) {
    return this.clubs.updateInfo(user.id, clubId, body);
  }

  @Get('me/managed-clubs')
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  managedClubs(@CurrentUser() user: AuthUser) {
    return this.clubs.managedClubs(user.id);
  }

  @Get('me/follows')
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  follows(@CurrentUser() user: AuthUser) {
    return this.clubs.followedClubs(user.id);
  }

  @Post('clubs/:clubId/follow')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  async follow(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
  ) {
    await this.clubs.follow(user.id, clubId);
  }

  @Delete('clubs/:clubId/follow')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  async unfollow(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
  ) {
    await this.clubs.unfollow(user.id, clubId);
  }

  @Post('clubs/:clubId/members')
  @ApiZodBody(AddMemberDto)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  addMember(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Body() body: AddMemberDto,
  ) {
    return this.clubs.addMember(user.id, clubId, body);
  }

  @Get('clubs/:clubId/members')
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  listMembers(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
  ) {
    return this.clubs.listMembers(user.id, clubId);
  }

  @Get('clubs/:clubId/member-candidates')
  @ApiZodQuery(MemberCandidatesQueryDto)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  findMemberCandidates(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Query() query: MemberCandidatesQueryDto,
  ) {
    return this.clubs.findMemberCandidates(user.id, clubId, query.q);
  }

  @Delete('clubs/:clubId/membership')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  leave(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
  ) {
    return this.clubs.leave(user.id, clubId);
  }

  @Delete('clubs/:clubId/members/:userId')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  async removeMember(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Param('userId', ParseUUIDPipe) userId: string,
  ) {
    await this.clubs.removeMember(user.id, clubId, userId);
  }
}
