import { Component, computed, inject } from '@angular/core';
import { LoadState } from '../../components/load-state/load-state';
import { AdminList, AdminListRow } from '../shared/admin-list';
import { AdminPageHeader } from '../shared/admin-page-header';
import { CrudAdminPage } from '../shared/crud-admin-page';
import { SkillService } from '../../services/skill.service';
import { Skill } from '../../models/skill';
import { SKILL_CATEGORIES, SkillDialog } from './skill-dialog';

@Component({
  selector: 'app-skills-admin',
  imports: [LoadState, AdminList, AdminPageHeader],
  template: `
    <app-admin-page-header title="Skills" description="Shown on the Skills page, grouped by category."
                           addLabel="Add skill" (add)="open(null)" />
    <app-load-state [resource]="resource" what="skills" />
    @if (resource.hasValue()) {
      <app-admin-list [rows]="rows()" emptyText="No skills yet. Add your first one."
                      (edit)="open(byId($event))" (remove)="remove(byId($event))" />
    }
  `,
})
export class SkillsAdmin extends CrudAdminPage<Skill> {
  private readonly service = inject(SkillService);
  protected readonly resource = this.service.skills;
  protected readonly api = this.service.api;
  protected readonly dialogComponent = SkillDialog;
  protected readonly noun = 'skill';
  protected describe = (skill: Skill) => skill.name;

  protected readonly rows = computed<AdminListRow[]>(() => {
    if (!this.resource.hasValue()) {
      return [];
    }
    const label = (value: string) => SKILL_CATEGORIES.find(c => c.value === value)?.label ?? value;
    return [...this.resource.value().content]
      .sort((a, b) => a.category.localeCompare(b.category) || b.proficiency - a.proficiency)
      .map(skill => ({
        id: skill.id,
        title: skill.name,
        subtitle: label(skill.category) + (skill.yearsOfExperience ? ` · ${skill.yearsOfExperience} yrs` : ''),
        meta: '●'.repeat(skill.proficiency) + '○'.repeat(5 - skill.proficiency),
      }));
  });
}
