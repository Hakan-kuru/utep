import { Global, Module } from '@nestjs/common';
import { FirebaseIdentityService } from '../auth/firebase-identity.service';
import { FirebaseAdminService } from './firebase-admin.service';

// Global: guard'lar her modülde kullanılabilsin diye Firebase doğrulama ve eşleme servisleri burada.
@Global()
@Module({
  providers: [FirebaseAdminService, FirebaseIdentityService],
  exports: [FirebaseAdminService, FirebaseIdentityService],
})
export class FirebaseModule {}
