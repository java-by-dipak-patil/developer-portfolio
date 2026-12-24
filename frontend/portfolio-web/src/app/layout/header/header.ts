import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatMenu, MatMenuItem, MatMenuTrigger } from '@angular/material/menu';
import { MatTooltip } from '@angular/material/tooltip';
import { ThemeService } from '../../services/theme.service';
import { ProfileService } from '../../services/profile.service';
import { initials } from '../../utils/initials';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive, MatButton, MatIconButton, MatIcon,
            MatMenu, MatMenuItem, MatMenuTrigger, MatTooltip],
  templateUrl: './header.html',
  styleUrl: './header.scss',
})
export class Header {
  protected readonly themeService = inject(ThemeService);
  /** Shows an "Admin" shortcut while you're logged in; visitors never see it. */
  protected readonly auth = inject(AuthService);
  private readonly profile = inject(ProfileService).profile;

  /** Name from the profile (same request the Home page uses), with a fallback while it loads. */
  protected readonly name = computed(() => (this.profile.hasValue() ? this.profile.value().fullName : 'Portfolio'));
  protected readonly initials = computed(() => initials(this.name()));

  protected readonly links = [
    { path: '/skills', label: 'Skills' },
    { path: '/experience', label: 'Experience' },
    { path: '/projects', label: 'Projects' },
    { path: '/education', label: 'Education' },
    { path: '/certifications', label: 'Certifications' },
    { path: '/contact', label: 'Contact' },
  ];
}
