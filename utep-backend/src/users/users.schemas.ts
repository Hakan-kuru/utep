import { createZodDto } from 'nestjs-zod';
import { z } from 'zod';

// Firebase ile hesap açıldıktan sonra yerel profil. E-posta Firebase token'ından alınır.
const createProfileSchema = z.object({
  universityId: z.uuid(),
  departmentId: z.uuid(),
  firstName: z.string().trim().min(1).max(100),
  lastName: z.string().trim().min(1).max(100),
  studentNumber: z.string().trim().min(1).max(32),
});

export class CreateProfileDto extends createZodDto(createProfileSchema) {}
