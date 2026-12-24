import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from '@angular/material/dialog';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { CertificationService } from '../../services/certification.service';
import { Certification, CertificationRequest } from '../../models/certification';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean, orEmpty } from '../../utils/clean';
import { dateRangeRules } from '../../utils/form-rules';

@Component({
  selector: 'app-certification-dialog',
  imports: [FormField, MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatFormField, MatLabel,
            MatError, MatHint, MatInput, MatButton, MatIcon],
  templateUrl: './certification-dialog.html',
})
export class CertificationDialog {
  private readonly existing = inject<Certification | null>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<CertificationDialog, boolean>);
  private readonly service = inject(CertificationService);

  protected readonly isEdit = this.existing !== null;

  protected readonly model = signal({
    certificationName: this.existing?.certificationName ?? '',
    issuingOrganization: this.existing?.issuingOrganization ?? '',
    issueDate: this.existing?.issueDate ?? '',
    expiryDate: orEmpty(this.existing?.expiryDate),
    credentialId: orEmpty(this.existing?.credentialId),
    credentialUrl: orEmpty(this.existing?.credentialUrl),
  });

  // Mirrors CertificationRequest.java; the URL format is checked by the API and shown under the field
  protected readonly certificationForm = form(this.model, path => {
    required(path.certificationName, { message: 'Name is required' });
    maxLength(path.certificationName, 200, { message: 'Cannot exceed 200 characters' });
    required(path.issuingOrganization, { message: 'Issuer is required' });
    maxLength(path.issuingOrganization, 150, { message: 'Cannot exceed 150 characters' });
    required(path.issueDate, { message: 'Issue date is required' });
    maxLength(path.credentialId, 100, { message: 'Cannot exceed 100 characters' });
    maxLength(path.credentialUrl, 500, { message: 'Cannot exceed 500 characters' });
    dateRangeRules(path.issueDate, path.expiryDate, { startLabel: 'the issue date', endLabel: 'Expiry date', allowFutureEnd: true });
  });

  protected readonly error = signal<string | null>(null);

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.certificationForm, {
      action: async () => {
        try {
          const body = clean(this.model()) as unknown as CertificationRequest;
          await (this.existing ? this.service.api.update(this.existing.id, body) : this.service.api.create(body));
          this.dialogRef.close(true);
          return undefined;
        } catch (error) {
          const result = toApiErrorResult(error, this.certificationForm);
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
