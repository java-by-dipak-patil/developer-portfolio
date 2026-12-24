import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from '@angular/material/dialog';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatCheckbox } from '@angular/material/checkbox';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { EducationService } from '../../services/education.service';
import { Education, EducationRequest } from '../../models/education';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean, orEmpty } from '../../utils/clean';
import { dateRangeRules } from '../../utils/form-rules';

@Component({
  selector: 'app-education-dialog',
  imports: [FormField, MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatFormField, MatLabel,
            MatError, MatHint, MatInput, MatCheckbox, MatButton, MatIcon],
  templateUrl: './education-dialog.html',
})
export class EducationDialog {
  private readonly existing = inject<Education | null>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<EducationDialog, boolean>);
  private readonly service = inject(EducationService);

  protected readonly isEdit = this.existing !== null;

  protected readonly model = signal({
    institution: this.existing?.institution ?? '',
    degree: this.existing?.degree ?? '',
    specialization: orEmpty(this.existing?.specialization),
    startDate: this.existing?.startDate ?? '',
    endDate: orEmpty(this.existing?.endDate),
    currentlyStudying: this.existing?.currentlyStudying ?? false,
    grade: orEmpty(this.existing?.grade),
    description: orEmpty(this.existing?.description),
  });

  // Mirrors EducationRequest.java
  protected readonly educationForm = form(this.model, path => {
    required(path.institution, { message: 'Institution is required' });
    maxLength(path.institution, 150, { message: 'Cannot exceed 150 characters' });
    required(path.degree, { message: 'Degree is required' });
    maxLength(path.degree, 150, { message: 'Cannot exceed 150 characters' });
    maxLength(path.specialization, 150, { message: 'Cannot exceed 150 characters' });
    required(path.startDate, { message: 'Start date is required' });
    maxLength(path.grade, 50, { message: 'Cannot exceed 50 characters' });
    maxLength(path.description, 2000, { message: 'Cannot exceed 2000 characters' });
    dateRangeRules(path.startDate, path.endDate, { ongoing: path.currentlyStudying, ongoingLabel: "you're still studying" });
  });

  protected readonly error = signal<string | null>(null);

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.educationForm, {
      action: async () => {
        try {
          const value = this.model();
          const body = clean({ ...value, endDate: value.currentlyStudying ? '' : value.endDate }) as unknown as EducationRequest;
          await (this.existing ? this.service.api.update(this.existing.id, body) : this.service.api.create(body));
          this.dialogRef.close(true);
          return undefined;
        } catch (error) {
          const result = toApiErrorResult(error, this.educationForm);
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
