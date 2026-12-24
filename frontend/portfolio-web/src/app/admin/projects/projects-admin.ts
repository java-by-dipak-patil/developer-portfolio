import { Component, computed, inject } from '@angular/core';
import { LoadState } from '../../components/load-state/load-state';
import { AdminList, AdminListRow } from '../shared/admin-list';
import { AdminPageHeader } from '../shared/admin-page-header';
import { CrudAdminPage } from '../shared/crud-admin-page';
import { ProjectService } from '../../services/project.service';
import { Project } from '../../models/project';
import { ProjectDialog } from './project-dialog';

@Component({
  selector: 'app-projects-admin',
  imports: [LoadState, AdminList, AdminPageHeader],
  template: `
    <app-admin-page-header title="Projects" description="Newest first. The top three are featured on the Home page."
                           addLabel="Add project" (add)="open(null)" />
    <app-load-state [resource]="resource" what="projects" />
    @if (resource.hasValue()) {
      <app-admin-list [rows]="rows()" emptyText="No projects yet."
                      (edit)="open(byId($event))" (remove)="remove(byId($event))" />
    }
  `,
})
export class ProjectsAdmin extends CrudAdminPage<Project> {
  private readonly service = inject(ProjectService);
  protected readonly resource = this.service.projects;
  protected readonly api = this.service.api;
  protected readonly dialogComponent = ProjectDialog;
  protected readonly noun = 'project';
  protected describe = (project: Project) => project.title;

  protected readonly rows = computed<AdminListRow[]>(() =>
    this.resource.hasValue()
      ? this.resource.value().content.map((project, index) => ({
          id: project.id,
          title: project.title,
          subtitle: project.technologies,
          badge: index < 3 ? 'Featured' : null,
          meta: project.githubUrl ? 'GitHub ✓' : null,
        }))
      : []
  );
}
