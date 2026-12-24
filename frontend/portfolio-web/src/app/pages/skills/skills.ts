import { Component, computed, inject } from '@angular/core';
import { PageHeader } from '../../components/page-header/page-header';
import { LoadState } from '../../components/load-state/load-state';
import { SkillService } from '../../services/skill.service';
import { Skill, SkillCategory } from '../../models/skill';

const CATEGORY_LABELS: Record<SkillCategory, string> = {
  BACKEND: 'Backend',
  FRONTEND: 'Frontend',
  DATABASE: 'Database',
  CLOUD: 'Cloud',
  DEVOPS: 'DevOps',
  TOOLS: 'Tools',
};

@Component({
  selector: 'app-skills',
  imports: [PageHeader, LoadState],
  templateUrl: './skills.html',
  styleUrl: './skills.scss',
})
export class Skills {
  protected readonly skills = inject(SkillService).skills;
  protected readonly levels = [1, 2, 3, 4, 5];

  /** Skills grouped by category, in a fixed category order, skipping empty categories. */
  protected readonly groups = computed(() => {
    if (!this.skills.hasValue()) {
      return [];
    }
    const byCategory = new Map<SkillCategory, Skill[]>();
    for (const skill of this.skills.value().content) {
      byCategory.set(skill.category, [...(byCategory.get(skill.category) ?? []), skill]);
    }
    return (Object.keys(CATEGORY_LABELS) as SkillCategory[])
      .filter(category => byCategory.has(category))
      .map(category => ({ label: CATEGORY_LABELS[category], skills: byCategory.get(category)! }));
  });
}
