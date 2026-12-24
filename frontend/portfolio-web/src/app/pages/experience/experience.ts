import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatChip, MatChipSet } from '@angular/material/chips';
import { MatIcon } from '@angular/material/icon';
import { PageHeader } from '../../components/page-header/page-header';
import { LoadState } from '../../components/load-state/load-state';
import { ExperienceService } from '../../services/experience.service';
import { EmploymentType } from '../../models/experience';
import { splitTechnologies } from '../../utils/technologies';

@Component({
  selector: 'app-experience',
  imports: [PageHeader, DatePipe, MatChipSet, MatChip, MatIcon, LoadState],
  templateUrl: './experience.html',
  styleUrl: './experience.scss',
})
export class Experience {
  protected readonly experiences = inject(ExperienceService).experiences;

  protected readonly employmentTypeLabels: Record<EmploymentType, string> = {
    FULL_TIME: 'Full-time',
    PART_TIME: 'Part-time',
    CONTRACT: 'Contract',
    FREELANCE: 'Freelance',
    INTERNSHIP: 'Internship',
  };

  protected readonly splitTechnologies = splitTechnologies;
}
