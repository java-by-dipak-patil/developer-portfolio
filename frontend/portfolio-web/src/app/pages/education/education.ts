import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatIcon } from '@angular/material/icon';
import { PageHeader } from '../../components/page-header/page-header';
import { LoadState } from '../../components/load-state/load-state';
import { EducationService } from '../../services/education.service';

@Component({
  selector: 'app-education',
  imports: [PageHeader, DatePipe, MatIcon, LoadState],
  templateUrl: './education.html',
  styleUrl: './education.scss',
})
export class Education {
  protected readonly educations = inject(EducationService).educations;
}
