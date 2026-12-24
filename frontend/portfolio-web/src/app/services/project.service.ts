import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { Project } from '../models/project';

@Injectable({ providedIn: 'root' })
export class ProjectService {
  // Newest projects first
  readonly projects = httpResource<PagedResponse<Project>>(
    () => '/api/projects?size=100&sortBy=createdAt&direction=desc'
  );
}
