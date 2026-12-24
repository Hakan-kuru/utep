import { createZodDto } from 'nestjs-zod';
import { z } from 'zod';

const addMemberSchema = z.object({
  userId: z.uuid(),
  role: z.enum(['VICE_PRESIDENT', 'MANAGER']),
});

const updateClubSchema = z.object({
  name: z.string().trim().min(2).max(120).optional(),
  description: z.string().trim().max(2000).nullable().optional(),
});

const memberCandidatesQuerySchema = z.object({
  q: z.string().trim().min(2).max(100),
});

export class UpdateClubDto extends createZodDto(updateClubSchema) {}
export class AddMemberDto extends createZodDto(addMemberSchema) {}
export class MemberCandidatesQueryDto extends createZodDto(memberCandidatesQuerySchema) {}
