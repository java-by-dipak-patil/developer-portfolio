import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { LoadState } from '../../components/load-state/load-state';
import { AdminList, AdminListRow } from '../shared/admin-list';
import { AdminPageHeader } from '../shared/admin-page-header';
import { CrudAdminPage } from '../shared/crud-admin-page';
import { EducationService } from '../../services/education.service';
import { Education } from '../../models/education';
import { EducationDialog } from './education-dialog';

@Component({
  selector: 'app-education-admin',
  imports: [LoadState, AdminList, AdminPageHeader],
  providers: [DatePipe],
  template: `
    <app-admin-page-header title="Education" description="Degrees and qualifications, newest first."
                           addLabel="Add education" (add)="open(null)" />
    <app-load-state [resource]="resource" what="education" />
    @if (resource.hasValue()) {
      <app-admin-list [rows]="rows()" emptyText="No education yet."
                      (edit)="open(byId($event))" (remove)="remove(byId($event))" />
    }
  `,
})
export class EducationAdmin extends CrudAdminPage<Education> {
  private readonly service = inject(EducationService);
  private readonly datePipe = inject(DatePipe);
  protected readonly resource = this.service.educations;
  protected readonly api = this.service.api;
  protected readonly dialogComponent = EducationDialog;
  protected readonly noun = 'education entry';
  protected describe = (entry: Education) => `${entry.degree}, ${entry.institution}`;

  protected readonly rows = computed<AdminListRow[]>(() =>
    this.resource.hasValue()
      ? this.resource.value().content.map(entry => ({
          id: entry.id,
          title: entry.degree + (entry.specialization ? ` in ${entry.specialization}` : ''),
          subtitle: entry.institution + (entry.grade ? ` · ${entry.grade}` : ''),
          badge: entry.currentlyStudying ? 'Current' : null,
          meta: `${this.datePipe.transform(entry.startDate, 'yyyy')} – ${
            entry.currentlyStudying ? 'Present' : this.datePipe.transform(entry.endDate, 'yyyy')}`,
        }))
      : []
  );
}
