import { Component, Resource, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIcon } from '@angular/material/icon';
import { AuthService } from '../../core/auth/auth.service';
import { ProfileService } from '../../services/profile.service';
import { SkillService } from '../../services/skill.service';
import { ExperienceService } from '../../services/experience.service';
import { ProjectService } from '../../services/project.service';
import { EducationService } from '../../services/education.service';
import { CertificationService } from '../../services/certification.service';
import { InboxService } from '../shared/inbox.service';
import { PagedResponse } from '../../models/paged-response';

interface Section {
  label: string;
  icon: string;
  path: string;
  /** Any list resource: only its totalElements is needed here. */
  resource: Resource<PagedResponse<unknown> | undefined>;
}

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, MatIcon],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  protected readonly auth = inject(AuthService);
  private readonly profile = inject(ProfileService).profile;
  private readonly unread = inject(InboxService).unread;

  // Same shared resources as the public pages: no extra requests if they're already loaded
  private readonly sections: Section[] = [
    { label: 'Skills', icon: 'bolt', path: '/admin/skills', resource: inject(SkillService).skills },
    { label: 'Experience', icon: 'work', path: '/admin/experience', resource: inject(ExperienceService).experiences },
    { label: 'Projects', icon: 'rocket_launch', path: '/admin/projects', resource: inject(ProjectService).projects },
    { label: 'Education', icon: 'school', path: '/admin/education', resource: inject(EducationService).educations },
    { label: 'Certifications', icon: 'workspace_premium', path: '/admin/certifications', resource: inject(CertificationService).certifications },
  ];

  protected readonly cards = computed(() =>
    this.sections.map(section => ({
      ...section,
      count: section.resource.hasValue() ? section.resource.value().totalElements : null,
    }))
  );

  protected readonly unreadCount = computed(() => (this.unread.hasValue() ? this.unread.value().totalElements : null));
  protected readonly hasProfile = computed(() => this.profile.hasValue());
  protected readonly firstName = computed(() =>
    this.profile.hasValue() ? this.profile.value().fullName.split(' ')[0] : this.auth.username()
  );
}
