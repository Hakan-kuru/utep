import { Injectable, Logger } from '@nestjs/common';
import { EmailCodePurpose } from '../../generated/prisma/client';

// Gönderim sağlayıcısı: Resend (HTTP API). RESEND_API_KEY ve MAIL_FROM ortam değişkenleri gerekir.
// Anahtar yoksa geliştirme ortamında kod yalnızca sunucu logunda görünür; production'da hata verilir.
@Injectable()
export class MailService {
  private readonly logger = new Logger(MailService.name);

  async sendEmailCode(to: string, purpose: EmailCodePurpose, code: string): Promise<void> {
    const subject =
      purpose === EmailCodePurpose.VERIFY_EMAIL
        ? 'UTEP e-posta doğrulama kodu'
        : 'UTEP şifre sıfırlama kodu';
    const text =
      `Kodunuz: ${code}\n\n` +
      'Kod 10 dakika geçerlidir. Bu isteği siz yapmadıysanız bu e-postayı yok sayabilirsiniz.';

    const apiKey = process.env.RESEND_API_KEY;
    if (!apiKey) {
      if (process.env.NODE_ENV === 'production') {
        throw new Error('Mail provider is not configured (RESEND_API_KEY)');
      }
      this.logger.warn(`[dev mail] to=${to} subject="${subject}" code=${code}`);
      return;
    }

    const from = process.env.MAIL_FROM;
    if (!from) {
      throw new Error('MAIL_FROM is not configured');
    }

    const response = await fetch('https://api.resend.com/emails', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${apiKey}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ from, to: [to], subject, text }),
    });
    if (!response.ok) {
      throw new Error(`Mail send failed with status ${response.status}`);
    }
  }
}
