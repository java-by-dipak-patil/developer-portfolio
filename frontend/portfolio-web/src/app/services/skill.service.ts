import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { crudApi } from '../utils/crud';
import { Skill, SkillRequest } from '../models/skill';

@Injectable({ providedIn: 'root' })
export class SkillService {
  // A portfolio has a handful of skills, so load them all in one page, strongest first
  readonly skills = httpResource<PagedResponse<Skill>>(
    () => '/api/skills?size=100&sortBy=proficiency&direction=desc'
  );

  /** Admin only: create / update / delete. Call the resource's reload() afterwards. */
  readonly api = crudApi<SkillRequest, Skill>(inject(HttpClient), '/api/skills');
}
