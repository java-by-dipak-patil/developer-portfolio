import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatCard, MatCardActions, MatCardAvatar, MatCardContent, MatCardHeader, MatCardSubtitle, MatCardTitle } from '@angular/material/card';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { PageHeader } from '../../components/page-header/page-header';
import { LoadState } from '../../components/load-state/load-state';
import { CertificationService } from '../../services/certification.service';

@Component({
  selector: 'app-certifications',
  imports: [PageHeader, DatePipe, MatCard, MatCardAvatar, MatCardHeader, MatCardTitle, MatCardSubtitle, MatCardContent, MatCardActions,
            MatButton, MatIcon, LoadState],
  templateUrl: './certifications.html',
  styleUrl: './certifications.scss',
})
export class Certifications {
  protected readonly certifications = inject(CertificationService).certifications;
}
