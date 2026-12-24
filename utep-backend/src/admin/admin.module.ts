import { ClubsModule } from '../clubs/clubs.module';
import { ClubApplicationsModule } from '../club-applications/club-applications.module';
import { EventsModule } from '../events/events.module';
import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module';
import { AdminController } from './admin.controller';
import { AdminService } from './admin.service';

@Module({
  imports: [AuthModule, ClubsModule, ClubApplicationsModule, EventsModule],
  controllers: [AdminController],
  providers: [AdminService],
})
export class AdminModule {}
