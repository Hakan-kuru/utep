import { Injectable } from '@nestjs/common';
import { readFileSync } from 'fs';
import { cert, getApps, initializeApp } from 'firebase-admin/app';
import { DecodedIdToken, getAuth, Auth } from 'firebase-admin/auth';
import { requireEnv } from '../common/env';

// Firebase Admin SDK'yı ilk kullanımda başlatır. Servis anahtarı FIREBASE_SERVICE_ACCOUNT_PATH
// ile verilen dosyadan okunur; dosya repo dışında tutulmalıdır.
@Injectable()
export class FirebaseAdminService {
  private auth?: Auth;

  verifyIdToken(token: string): Promise<DecodedIdToken> {
    // checkRevoked: şifre değişimi veya hesap devre dışı bırakma sonrası eski token'lar reddedilir.
    return this.getAuth().verifyIdToken(token, true);
  }

  private getAuth(): Auth {
    if (!this.auth) {
      const serviceAccount = JSON.parse(
        readFileSync(requireEnv('FIREBASE_SERVICE_ACCOUNT_PATH'), 'utf8'),
      );
      const app =
        getApps()[0] ?? initializeApp({ credential: cert(serviceAccount) });
      this.auth = getAuth(app);
    }
    return this.auth;
  }
}
