import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogActions, MatDialogClose, MatDialogContent, MatDialogRef, MatDialogTitle } from '@angular/material/dialog';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { ProjectService } from '../../services/project.service';
import { Project, ProjectRequest } from '../../models/project';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean, orEmpty } from '../../utils/clean';

@Component({
  selector: 'app-project-dialog',
  imports: [FormField, MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatFormField, MatLabel,
            MatError, MatHint, MatInput, MatButton, MatIcon],
  templateUrl: './project-dialog.html',
})
export class ProjectDialog {
  private readonly existing = inject<Project | null>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ProjectDialog, boolean>);
  private readonly service = inject(ProjectService);

  protected readonly isEdit = this.existing !== null;

  protected readonly model = signal({
    title: this.existing?.title ?? '',
    description: orEmpty(this.existing?.description),
    technologies: orEmpty(this.existing?.technologies),
    githubUrl: orEmpty(this.existing?.githubUrl),
    liveUrl: orEmpty(this.existing?.liveUrl),
    imageUrl: orEmpty(this.existing?.imageUrl),
  });

  // Mirrors ProjectRequest.java; URL formats are checked by the API and shown under each field
  protected readonly projectForm = form(this.model, path => {
    required(path.title, { message: 'Title is required' });
    maxLength(path.title, 150, { message: 'Cannot exceed 150 characters' });
    maxLength(path.description, 2000, { message: 'Cannot exceed 2000 characters' });
    maxLength(path.technologies, 500, { message: 'Cannot exceed 500 characters' });
    maxLength(path.githubUrl, 500, { message: 'Cannot exceed 500 characters' });
    maxLength(path.liveUrl, 500, { message: 'Cannot exceed 500 characters' });
    maxLength(path.imageUrl, 500, { message: 'Cannot exceed 500 characters' });
  });

  protected readonly error = signal<string | null>(null);

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.projectForm, {
      action: async () => {
        try {
          const body = clean(this.model()) as unknown as ProjectRequest;
          await (this.existing ? this.service.api.update(this.existing.id, body) : this.service.api.create(body));
          this.dialogRef.close(true);
          return undefined;
        } catch (error) {
          const result = toApiErrorResult(error, this.projectForm);
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
