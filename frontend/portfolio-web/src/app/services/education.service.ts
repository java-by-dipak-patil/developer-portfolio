import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { crudApi } from '../utils/crud';
import { Education, EducationRequest } from '../models/education';

@Injectable({ providedIn: 'root' })
export class EducationService {
  // The API sorts by startDate, newest first, by default
  readonly educations = httpResource<PagedResponse<Education>>(() => '/api/education?size=100');

  /** Admin only: create / update / delete. Call the resource's reload() afterwards. */
  readonly api = crudApi<EducationRequest, Education>(inject(HttpClient), '/api/education');
}
