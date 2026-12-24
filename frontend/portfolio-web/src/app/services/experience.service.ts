import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { crudApi } from '../utils/crud';
import { Experience, ExperienceRequest } from '../models/experience';

@Injectable({ providedIn: 'root' })
export class ExperienceService {
  // The API sorts by startDate, newest first, by default
  readonly experiences = httpResource<PagedResponse<Experience>>(() => '/api/experience?size=100');

  /** Admin only: create / update / delete. Call the resource's reload() afterwards. */
  readonly api = crudApi<ExperienceRequest, Experience>(inject(HttpClient), '/api/experience');
}
