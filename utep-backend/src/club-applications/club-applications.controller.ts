import { Body, Controller, Get, Post, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiTags } from '@nestjs/swagger';
import { ApiZodBody } from '../common/swagger';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { ClubApplicationsService } from './club-applications.service';
import { CreateClubApplicationDto } from './club-applications.schemas';

@ApiTags('club-applications')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard)
@Controller()
export class ClubApplicationsController {
  constructor(private readonly applications: ClubApplicationsService) {}

  @Post('club-applications')
  @ApiZodBody(CreateClubApplicationDto)
  apply(@CurrentUser() user: AuthUser, @Body() body: CreateClubApplicationDto) {
    return this.applications.apply(user.id, body);
  }

  @Get('me/club-applications')
  listMine(@CurrentUser() user: AuthUser) {
    return this.applications.listMine(user.id);
  }
}
