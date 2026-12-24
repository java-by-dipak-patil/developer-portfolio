import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { Certification } from '../models/certification';

@Injectable({ providedIn: 'root' })
export class CertificationService {
  // The API sorts by issueDate, newest first, by default
  readonly certifications = httpResource<PagedResponse<Certification>>(() => '/api/certifications?size=100');
}
