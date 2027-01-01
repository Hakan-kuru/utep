import {
  CanActivate,
  ExecutionContext,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import { FirebaseIdentityService } from '../firebase-identity.service';

// Yalnızca token'ı doğrular; yerel kullanıcı aranmaz. Profil oluşturma için kullanılır.
@Injectable()
export class FirebaseTokenGuard implements CanActivate {
  constructor(private readonly identity: FirebaseIdentityService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest();
    const decoded = await this.identity.verify(request.headers.authorization);
    if (!decoded) {
      throw new UnauthorizedException();
    }
    request.firebase = decoded;
    return true;
  }
}
