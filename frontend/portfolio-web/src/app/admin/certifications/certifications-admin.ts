import { Component, computed, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { LoadState } from '../../components/load-state/load-state';
import { AdminList, AdminListRow } from '../shared/admin-list';
import { AdminPageHeader } from '../shared/admin-page-header';
import { CrudAdminPage } from '../shared/crud-admin-page';
import { CertificationService } from '../../services/certification.service';
import { Certification } from '../../models/certification';
import { CertificationDialog } from './certification-dialog';

@Component({
  selector: 'app-certifications-admin',
  imports: [LoadState, AdminList, AdminPageHeader],
  providers: [DatePipe],
  template: `
    <app-admin-page-header title="Certifications" description="Shown as cards with a validity badge."
                           addLabel="Add certification" (add)="open(null)" />
    <app-load-state [resource]="resource" what="certifications" />
    @if (resource.hasValue()) {
      <app-admin-list [rows]="rows()" emptyText="No certifications yet."
                      (edit)="open(byId($event))" (remove)="remove(byId($event))" />
    }
  `,
})
export class CertificationsAdmin extends CrudAdminPage<Certification> {
  private readonly service = inject(CertificationService);
  private readonly datePipe = inject(DatePipe);
  protected readonly resource = this.service.certifications;
  protected readonly api = this.service.api;
  protected readonly dialogComponent = CertificationDialog;
  protected readonly noun = 'certification';
  protected describe = (cert: Certification) => cert.certificationName;

  protected readonly rows = computed<AdminListRow[]>(() =>
    this.resource.hasValue()
      ? this.resource.value().content.map(cert => ({
          id: cert.id,
          title: cert.certificationName,
          subtitle: cert.issuingOrganization,
          badge: cert.expired ? 'Expired' : null,
          meta: `Issued ${this.datePipe.transform(cert.issueDate, 'MMM yyyy')}`,
        }))
      : []
  );
}
