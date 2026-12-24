import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from '@angular/material/dialog';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatSelect, MatOption } from '@angular/material/select';
import { MatCheckbox } from '@angular/material/checkbox';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { ExperienceService } from '../../services/experience.service';
import { EmploymentType, Experience, ExperienceRequest } from '../../models/experience';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean, orEmpty } from '../../utils/clean';
import { dateRangeRules } from '../../utils/form-rules';

export const EMPLOYMENT_TYPES: { value: EmploymentType; label: string }[] = [
  { value: 'FULL_TIME', label: 'Full-time' },
  { value: 'PART_TIME', label: 'Part-time' },
  { value: 'CONTRACT', label: 'Contract' },
  { value: 'FREELANCE', label: 'Freelance' },
  { value: 'INTERNSHIP', label: 'Internship' },
];

@Component({
  selector: 'app-experience-dialog',
  imports: [FormField, MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatFormField, MatLabel,
            MatError, MatHint, MatInput, MatSelect, MatOption, MatCheckbox, MatButton, MatIcon],
  templateUrl: './experience-dialog.html',
})
export class ExperienceDialog {
  private readonly existing = inject<Experience | null>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ExperienceDialog, boolean>);
  private readonly service = inject(ExperienceService);

  protected readonly isEdit = this.existing !== null;
  protected readonly employmentTypes = EMPLOYMENT_TYPES;

  // Text inputs work with '' rather than null; clean() turns '' back into null for the API
  protected readonly model = signal({
    companyName: this.existing?.companyName ?? '',
    jobTitle: this.existing?.jobTitle ?? '',
    employmentType: this.existing?.employmentType ?? ('FULL_TIME' as EmploymentType),
    location: orEmpty(this.existing?.location),
    startDate: this.existing?.startDate ?? '',
    endDate: orEmpty(this.existing?.endDate),
    currentlyWorking: this.existing?.currentlyWorking ?? false,
    description: orEmpty(this.existing?.description),
    technologies: orEmpty(this.existing?.technologies),
  });

  // Mirrors ExperienceRequest.java (including its @ValidDateRange)
  protected readonly experienceForm = form(this.model, path => {
    required(path.companyName, { message: 'Company is required' });
    maxLength(path.companyName, 150, { message: 'Cannot exceed 150 characters' });
    required(path.jobTitle, { message: 'Job title is required' });
    maxLength(path.jobTitle, 150, { message: 'Cannot exceed 150 characters' });
    maxLength(path.location, 150, { message: 'Cannot exceed 150 characters' });
    required(path.startDate, { message: 'Start date is required' });
    maxLength(path.description, 4000, { message: 'Cannot exceed 4000 characters' });
    maxLength(path.technologies, 500, { message: 'Cannot exceed 500 characters' });
    dateRangeRules(path.startDate, path.endDate, { ongoing: path.currentlyWorking, ongoingLabel: 'you still work here' });
  });

  protected readonly error = signal<string | null>(null);

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.experienceForm, {
      action: async () => {
        try {
          const value = this.model();
          // A current job has no end date (the API rejects one)
          const body = clean({ ...value, endDate: value.currentlyWorking ? '' : value.endDate }) as unknown as ExperienceRequest;
          await (this.existing ? this.service.api.update(this.existing.id, body) : this.service.api.create(body));
          this.dialogRef.close(true);
          return undefined;
        } catch (error) {
          const result = toApiErrorResult(error, this.experienceForm);
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
