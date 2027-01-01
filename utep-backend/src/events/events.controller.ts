import {
  Body,
  Controller,
  Delete,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  ParseUUIDPipe,
  Patch,
  Post,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiTags } from '@nestjs/swagger';
import { ApiZodBody, ApiZodQuery } from '../common/swagger';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import type { AuthUser } from '../auth/decorators/current-user.decorator';
import { OptionalFirebaseGuard } from '../common/optional-firebase.guard';
import { EventsService } from './events.service';
import {
  CreateEventDto,
  ListEventsQueryDto,
  UpdateEventDto,
} from './events.schemas';

@ApiTags('events')
@Controller()
export class EventsController {
  constructor(private readonly events: EventsService) {}

  @Post('clubs/:clubId/events')
  @ApiZodBody(CreateEventDto)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  create(
    @CurrentUser() user: AuthUser,
    @Param('clubId', ParseUUIDPipe) clubId: string,
    @Body() body: CreateEventDto,
  ) {
    return this.events.create(user.id, clubId, body);
  }

  @Get('events')
  @ApiZodQuery(ListEventsQueryDto)
  @UseGuards(OptionalFirebaseGuard)
  list(@Query() query: ListEventsQueryDto, @CurrentUser() user: AuthUser | null) {
    return this.events.list(query, user);
  }

  @Get('events/:eventId')
  @UseGuards(OptionalFirebaseGuard)
  findOne(
    @Param('eventId', ParseUUIDPipe) eventId: string,
    @CurrentUser() user: AuthUser | null,
  ) {
    return this.events.findOne(eventId, user);
  }

  @Patch('events/:eventId')
  @ApiZodBody(UpdateEventDto)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  update(
    @CurrentUser() user: AuthUser,
    @Param('eventId', ParseUUIDPipe) eventId: string,
    @Body() body: UpdateEventDto,
  ) {
    return this.events.update(user.id, eventId, body);
  }

  @Post('events/:eventId/cancel')
  @HttpCode(HttpStatus.OK)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  cancel(
    @CurrentUser() user: AuthUser,
    @Param('eventId', ParseUUIDPipe) eventId: string,
  ) {
    return this.events.cancel(user.id, eventId);
  }

  @Delete('events/:eventId')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiBearerAuth()
  @UseGuards(FirebaseAuthGuard)
  async remove(
    @CurrentUser() user: AuthUser,
    @Param('eventId', ParseUUIDPipe) eventId: string,
  ) {
    await this.events.remove(user.id, eventId);
  }
}
