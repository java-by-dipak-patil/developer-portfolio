import { Component, inject, signal } from '@angular/core';
import { FormField, form, max, maxLength, min, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from '@angular/material/dialog';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatSelect, MatOption } from '@angular/material/select';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { SkillService } from '../../services/skill.service';
import { Skill, SkillCategory, SkillRequest } from '../../models/skill';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean } from '../../utils/clean';

export const SKILL_CATEGORIES: { value: SkillCategory; label: string }[] = [
  { value: 'BACKEND', label: 'Backend' },
  { value: 'FRONTEND', label: 'Frontend' },
  { value: 'DATABASE', label: 'Database' },
  { value: 'CLOUD', label: 'Cloud' },
  { value: 'DEVOPS', label: 'DevOps' },
  { value: 'TOOLS', label: 'Tools' },
];

const LEVELS = ['Beginner', 'Basic', 'Intermediate', 'Advanced', 'Expert'];

/** Add or edit a skill. Opened with the skill to edit, or null to add one; closes with true when saved. */
@Component({
  selector: 'app-skill-dialog',
  imports: [FormField, MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatFormField, MatLabel,
            MatError, MatHint, MatInput, MatSelect, MatOption, MatButton, MatIcon],
  templateUrl: './skill-dialog.html',
})
export class SkillDialog {
  private readonly existing = inject<Skill | null>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<SkillDialog, boolean>);
  private readonly skillService = inject(SkillService);

  protected readonly isEdit = this.existing !== null;
  protected readonly categories = SKILL_CATEGORIES;
  protected readonly levels = LEVELS.map((label, index) => ({ value: index + 1, label: `${index + 1} – ${label}` }));

  protected readonly model = signal<SkillRequest>({
    name: this.existing?.name ?? '',
    category: this.existing?.category ?? 'BACKEND',
    proficiency: this.existing?.proficiency ?? 3,
    yearsOfExperience: this.existing?.yearsOfExperience ?? null,
  });

  // Mirrors SkillRequest.java
  protected readonly skillForm = form(this.model, path => {
    required(path.name, { message: 'Name is required' });
    maxLength(path.name, 100, { message: 'Name cannot exceed 100 characters' });
    min(path.yearsOfExperience, 0, { message: 'Cannot be negative' });
    max(path.yearsOfExperience, 50, { message: 'Cannot exceed 50' });
  });

  protected readonly error = signal<string | null>(null);

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.skillForm, {
      action: async () => {
        try {
          const body = clean(this.model());
          await (this.existing ? this.skillService.api.update(this.existing.id, body) : this.skillService.api.create(body));
          this.dialogRef.close(true);
          return undefined;
        } catch (error) {
          // 409 = duplicate name: show it under the Name field
          const result = toApiErrorResult(error, this.skillForm, { conflictField: 'name' });
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
