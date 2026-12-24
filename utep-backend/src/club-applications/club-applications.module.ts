import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module';
import { ClubApplicationsController } from './club-applications.controller';
import { ClubApplicationsService } from './club-applications.service';

@Module({
  imports: [AuthModule],
  controllers: [ClubApplicationsController],
  providers: [ClubApplicationsService],
  exports: [ClubApplicationsService],
})
export class ClubApplicationsModule {}
