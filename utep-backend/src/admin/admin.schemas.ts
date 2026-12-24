import { createZodDto } from 'nestjs-zod';
import { z } from 'zod';

const nameField = z.string().trim().min(1).max(200);

const createUniversitySchema = z.object({ name: nameField });
const createFacultySchema = z.object({ name: nameField });
const createDepartmentSchema = z.object({ name: nameField });
const createClubSchema = z.object({
  name: z.string().trim().min(2).max(120),
  description: z.string().trim().max(2000).optional(),
  presidentId: z.uuid(),
});
const searchUsersQuerySchema = z.object({
  q: z.string().trim().min(2).max(100),
});
const listClubsQuerySchema = z.object({
  status: z.enum(['APPROVED', 'SUSPENDED']).optional(),
});

const listClubApplicationsQuerySchema = z.object({
  status: z.enum(['PENDING', 'APPROVED', 'REJECTED']).optional(),
});

export class CreateUniversityDto extends createZodDto(createUniversitySchema) {}
export class CreateFacultyDto extends createZodDto(createFacultySchema) {}
export class CreateDepartmentDto extends createZodDto(createDepartmentSchema) {}
export class CreateClubDto extends createZodDto(createClubSchema) {}
export class SearchUsersQueryDto extends createZodDto(searchUsersQuerySchema) {}
export class ListClubsQueryDto extends createZodDto(listClubsQuerySchema) {}
export class ListClubApplicationsQueryDto extends createZodDto(listClubApplicationsQuerySchema) {}
