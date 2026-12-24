import { Component, computed, input, signal } from '@angular/core';
import { MatCard, MatCardActions, MatCardContent, MatCardHeader, MatCardImage, MatCardTitle } from '@angular/material/card';
import { MatButton } from '@angular/material/button';
import { MatChip, MatChipSet } from '@angular/material/chips';
import { Project } from '../../models/project';
import { splitTechnologies } from '../../utils/technologies';
import { initials } from '../../utils/initials';

/** One project as a card. Reusable: the parent passes the project in. */
@Component({
  selector: 'app-project-card',
  imports: [MatCard, MatCardImage, MatCardHeader, MatCardTitle, MatCardContent, MatCardActions,
            MatButton, MatChipSet, MatChip],
  templateUrl: './project-card.html',
  styleUrl: './project-card.scss',
})
export class ProjectCard {
  /** Required: <app-project-card [project]="p" /> */
  readonly project = input.required<Project>();

  protected readonly technologies = computed(() => splitTechnologies(this.project().technologies));

  /** Set when the image URL fails to load, so the card hides it instead of showing a broken image. */
  protected readonly imageFailed = signal(false);

  /** Shown on the gradient banner when there's no screenshot. */
  protected readonly initials = computed(() => initials(this.project().title));
}
