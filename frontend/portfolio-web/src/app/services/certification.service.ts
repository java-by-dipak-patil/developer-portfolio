import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { crudApi } from '../utils/crud';
import { Certification, CertificationRequest } from '../models/certification';

@Injectable({ providedIn: 'root' })
export class CertificationService {
  // The API sorts by issueDate, newest first, by default
  readonly certifications = httpResource<PagedResponse<Certification>>(() => '/api/certifications?size=100');

  /** Admin only: create / update / delete. Call the resource's reload() afterwards. */
  readonly api = crudApi<CertificationRequest, Certification>(inject(HttpClient), '/api/certifications');
}
