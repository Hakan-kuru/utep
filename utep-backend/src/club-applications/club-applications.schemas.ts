import { createZodDto } from 'nestjs-zod';
import { z } from 'zod';

const createClubApplicationSchema = z.object({
  name: z.string().trim().min(2).max(120),
  description: z.string().trim().max(2000).optional(),
  // Varsayılan: başvuruyu yapan kişi. Verilirse aynı üniversiteden olmalı.
  representativeId: z.uuid().optional(),
});

export class CreateClubApplicationDto extends createZodDto(createClubApplicationSchema) {}
