import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { Experience } from '../models/experience';

@Injectable({ providedIn: 'root' })
export class ExperienceService {
  // The API sorts by startDate, newest first, by default
  readonly experiences = httpResource<PagedResponse<Experience>>(() => '/api/experience?size=100');
}
