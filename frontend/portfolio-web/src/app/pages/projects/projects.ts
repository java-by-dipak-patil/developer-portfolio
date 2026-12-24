import { Component, inject } from '@angular/core';
import { PageHeader } from '../../components/page-header/page-header';
import { LoadState } from '../../components/load-state/load-state';
import { ProjectCard } from '../../components/project-card/project-card';
import { ProjectService } from '../../services/project.service';

@Component({
  selector: 'app-projects',
  imports: [PageHeader, LoadState, ProjectCard],
  templateUrl: './projects.html',
  styleUrl: './projects.scss',
})
export class Projects {
  protected readonly projects = inject(ProjectService).projects;
}
