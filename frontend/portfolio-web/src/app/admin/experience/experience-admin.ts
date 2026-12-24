import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { LoadState } from '../../components/load-state/load-state';
import { AdminList, AdminListRow } from '../shared/admin-list';
import { AdminPageHeader } from '../shared/admin-page-header';
import { CrudAdminPage } from '../shared/crud-admin-page';
import { ExperienceService } from '../../services/experience.service';
import { Experience } from '../../models/experience';
import { ExperienceDialog } from './experience-dialog';

@Component({
  selector: 'app-experience-admin',
  imports: [LoadState, AdminList, AdminPageHeader],
  providers: [DatePipe],
  template: `
    <app-admin-page-header title="Experience" description="Your jobs, newest first, as shown on the Experience timeline."
                           addLabel="Add experience" (add)="open(null)" />
    <app-load-state [resource]="resource" what="experience" />
    @if (resource.hasValue()) {
      <app-admin-list [rows]="rows()" emptyText="No experience yet. Add your current or most recent job."
                      (edit)="open(byId($event))" (remove)="remove(byId($event))" />
    }
  `,
})
export class ExperienceAdmin extends CrudAdminPage<Experience> {
  private readonly service = inject(ExperienceService);
  private readonly datePipe = inject(DatePipe);
  protected readonly resource = this.service.experiences;
  protected readonly api = this.service.api;
  protected readonly dialogComponent = ExperienceDialog;
  protected readonly noun = 'experience';
  protected describe = (job: Experience) => `${job.jobTitle} at ${job.companyName}`;

  protected readonly rows = computed<AdminListRow[]>(() =>
    this.resource.hasValue()
      ? this.resource.value().content.map(job => ({
          id: job.id,
          title: job.jobTitle,
          subtitle: job.companyName,
          badge: job.currentlyWorking ? 'Current' : null,
          meta: `${this.datePipe.transform(job.startDate, 'MMM yyyy')} – ${
            job.currentlyWorking ? 'Present' : this.datePipe.transform(job.endDate, 'MMM yyyy')}`,
        }))
      : []
  );
}
