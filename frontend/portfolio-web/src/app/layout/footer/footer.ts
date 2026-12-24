import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatTooltip } from '@angular/material/tooltip';
import { ProfileService } from '../../services/profile.service';

@Component({
  selector: 'app-footer',
  imports: [RouterLink, MatIconButton, MatIcon, MatTooltip],
  templateUrl: './footer.html',
  styleUrl: './footer.scss',
})
export class Footer {
  protected readonly year = new Date().getFullYear();
  protected readonly profile = inject(ProfileService).profile;
}
