import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { map } from 'rxjs';
import { MatSidenav, MatSidenavContainer, MatSidenavContent } from '@angular/material/sidenav';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatTooltip } from '@angular/material/tooltip';
import { AuthService } from '../../core/auth/auth.service';
import { ThemeService } from '../../services/theme.service';
import { InboxService } from '../shared/inbox.service';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatSidenavContainer, MatSidenav, MatSidenavContent,
            MatButton, MatIconButton, MatIcon, MatTooltip],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss',
})
export class AdminLayout {
  protected readonly auth = inject(AuthService);
  protected readonly themeService = inject(ThemeService);
  private readonly unread = inject(InboxService).unread;

  /** Below 900px the sidebar slides over the content instead of sitting beside it. */
  protected readonly isMobile = toSignal(
    inject(BreakpointObserver).observe('(max-width: 900px)').pipe(map(result => result.matches)),
    { initialValue: false }
  );

  protected readonly unreadCount = computed(() => (this.unread.hasValue() ? this.unread.value().totalElements : 0));

  protected readonly links = [
    { path: '/admin', label: 'Dashboard', icon: 'dashboard', exact: true },
    { path: '/admin/profile', label: 'Profile', icon: 'person', exact: false },
    { path: '/admin/skills', label: 'Skills', icon: 'bolt', exact: false },
    { path: '/admin/experience', label: 'Experience', icon: 'work', exact: false },
    { path: '/admin/projects', label: 'Projects', icon: 'rocket_launch', exact: false },
    { path: '/admin/education', label: 'Education', icon: 'school', exact: false },
    { path: '/admin/certifications', label: 'Certifications', icon: 'workspace_premium', exact: false },
    { path: '/admin/inbox', label: 'Inbox', icon: 'inbox', exact: false },
  ];
}
