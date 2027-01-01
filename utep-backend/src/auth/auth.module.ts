import { Module } from '@nestjs/common';
import { RolesGuard } from './guards/roles.guard';

// Kimlik doğrulama Firebase'de (bkz. FirebaseModule). Bu modül yalnızca rol kontrolünü sağlar.
@Module({
  providers: [RolesGuard],
  exports: [RolesGuard],
})
export class AuthModule {}
