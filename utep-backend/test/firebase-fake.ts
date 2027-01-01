// Gerçek Firebase'e gitmeden test etmek için sahte doğrulayıcı.
// Token biçimi: "fake:<uid>:<email>:<verified>". Geçersiz biçim reddedilir.
export const fakeFirebase = {
  verifyIdToken: async (token: string) => {
    const [prefix, uid, email, verified] = token.split(':');
    if (prefix !== 'fake' || !uid) {
      throw new Error('invalid token');
    }
    return { uid, email, email_verified: verified === 'true' };
  },
};

export function fakeToken(uid: string, email: string, verified = true): string {
  return `fake:${uid}:${email}:${verified}`;
}
