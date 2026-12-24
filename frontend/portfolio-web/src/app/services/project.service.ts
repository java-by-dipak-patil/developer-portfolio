import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { crudApi } from '../utils/crud';
import { Project, ProjectRequest } from '../models/project';

@Injectable({ providedIn: 'root' })
export class ProjectService {
  // Newest projects first
  readonly projects = httpResource<PagedResponse<Project>>(
    () => '/api/projects?size=100&sortBy=createdAt&direction=desc'
  );

  /** Admin only: create / update / delete. Call the resource's reload() afterwards. */
  readonly api = crudApi<ProjectRequest, Project>(inject(HttpClient), '/api/projects');
}
