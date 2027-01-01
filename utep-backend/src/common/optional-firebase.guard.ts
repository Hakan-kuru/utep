import { CanActivate, ExecutionContext, Injectable } from '@nestjs/common';
import { FirebaseIdentityService } from '../auth/firebase-identity.service';

// Hem anonim hem oturumlu istekler için: geçerli token varsa request.user dolar, yoksa null kalır.
@Injectable()
export class OptionalFirebaseGuard implements CanActivate {
  constructor(private readonly identity: FirebaseIdentityService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest();
    request.user = null;
    const decoded = await this.identity.verify(request.headers.authorization);
    if (decoded) {
      request.user = (await this.identity.resolveUser(decoded)) ?? null;
    }
    return true;
  }
}
