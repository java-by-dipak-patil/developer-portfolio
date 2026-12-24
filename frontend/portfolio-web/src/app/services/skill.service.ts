import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { PagedResponse } from '../models/paged-response';
import { Skill } from '../models/skill';

@Injectable({ providedIn: 'root' })
export class SkillService {
  // A portfolio has a handful of skills, so load them all in one page, strongest first
  readonly skills = httpResource<PagedResponse<Skill>>(
    () => '/api/skills?size=100&sortBy=proficiency&direction=desc'
  );
}
