import {
  Body,
  Controller,
  Get,
  NotFoundException,
  Post,
  Req,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiTags } from '@nestjs/swagger';
import type { DecodedIdToken } from 'firebase-admin/auth';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { FirebaseTokenGuard } from '../auth/guards/firebase-token.guard';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { ApiZodBody } from '../common/swagger';
import { CreateProfileDto } from './users.schemas';
import { UsersService } from './users.service';

@ApiTags('users')
@ApiBearerAuth()
@Controller('users')
export class UsersController {
  constructor(private readonly users: UsersService) {}

  @Get('me')
  @UseGuards(FirebaseAuthGuard)
  async me(@CurrentUser() current: AuthUser) {
    const user = await this.users.findById(current.id);
    if (!user) {
      throw new NotFoundException('User not found');
    }
    return user;
  }

  // Firebase'de hesap açıldıktan sonra çağrılır; token yalnızca doğrulanır, yerel kullanıcı henüz yoktur.
  @Post('me')
  @ApiZodBody(CreateProfileDto)
  @UseGuards(FirebaseTokenGuard)
  createProfile(@Req() req: { firebase: DecodedIdToken }, @Body() body: CreateProfileDto) {
    return this.users.createFromFirebase(req.firebase, body);
  }
}
