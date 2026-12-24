import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { Education } from '../models/education';

@Injectable({ providedIn: 'root' })
export class EducationService {
  // The API sorts by startDate, newest first, by default
  readonly educations = httpResource<PagedResponse<Education>>(() => '/api/education?size=100');
}
