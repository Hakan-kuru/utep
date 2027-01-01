import {
  CanActivate,
  ExecutionContext,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import { FirebaseIdentityService } from '../firebase-identity.service';

// Firebase ID token zorunlu; token'a bağlı yerel kullanıcı request.user olarak eklenir.
@Injectable()
export class FirebaseAuthGuard implements CanActivate {
  constructor(private readonly identity: FirebaseIdentityService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest();
    const decoded = await this.identity.verify(request.headers.authorization);
    if (!decoded) {
      throw new UnauthorizedException();
    }
    const user = await this.identity.resolveUser(decoded);
    if (!user) {
      throw new UnauthorizedException('Account is not linked');
    }
    request.user = user;
    return true;
  }
}
