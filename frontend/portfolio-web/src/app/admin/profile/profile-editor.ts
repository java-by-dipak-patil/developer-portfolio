import { Component, effect, inject, signal, untracked } from '@angular/core';
import { FormField, email, form, maxLength, required, submit } from '@angular/forms/signals';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AdminPageHeader } from '../shared/admin-page-header';
import { ProfileService } from '../../services/profile.service';
import { ProfileRequest } from '../../models/profile';
import { toApiErrorResult } from '../../utils/api-errors';
import { clean, orEmpty } from '../../utils/clean';

const EMPTY = {
  fullName: '', headline: '', bio: '', location: '', email: '',
  photoUrl: '', resumeUrl: '', githubUrl: '', linkedinUrl: '', websiteUrl: '',
};

@Component({
  selector: 'app-profile-editor',
  imports: [FormField, MatFormField, MatLabel, MatError, MatHint, MatInput, MatButton, MatIcon, AdminPageHeader],
  templateUrl: './profile-editor.html',
  styleUrl: './profile-editor.scss',
})
export class ProfileEditor {
  private readonly profileService = inject(ProfileService);
  private readonly snackBar = inject(MatSnackBar);
  protected readonly profile = this.profileService.profile;

  protected readonly model = signal({ ...EMPTY });

  // Mirrors ProfileRequest.java; URL formats are checked by the API and shown under each field
  protected readonly profileForm = form(this.model, path => {
    required(path.fullName, { message: 'Your name is required' });
    maxLength(path.fullName, 100, { message: 'Cannot exceed 100 characters' });
    required(path.headline, { message: 'A headline is required' });
    maxLength(path.headline, 150, { message: 'Cannot exceed 150 characters' });
    maxLength(path.bio, 4000, { message: 'Cannot exceed 4000 characters' });
    maxLength(path.location, 100, { message: 'Cannot exceed 100 characters' });
    email(path.email, { message: 'Enter a valid email address' });
  });

  protected readonly error = signal<string | null>(null);
  private loaded = false;

  constructor() {
    // Fill the form once with the saved profile (a 404 means none yet: the form stays empty)
    effect(() => {
      if (!this.loaded && this.profile.hasValue()) {
        const p = this.profile.value();
        this.loaded = true;
        untracked(() => this.model.set({
          fullName: p.fullName, headline: p.headline, bio: orEmpty(p.bio), location: orEmpty(p.location),
          email: orEmpty(p.email), photoUrl: orEmpty(p.photoUrl), resumeUrl: orEmpty(p.resumeUrl),
          githubUrl: orEmpty(p.githubUrl), linkedinUrl: orEmpty(p.linkedinUrl), websiteUrl: orEmpty(p.websiteUrl),
        }));
      }
    });
  }

  protected async save(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);
    await submit(this.profileForm, {
      action: async () => {
        try {
          await this.profileService.save(clean(this.model()) as unknown as ProfileRequest);
          this.profile.reload(); // the public site shows the change immediately
          this.snackBar.open('Profile saved', undefined, { duration: 2500 });
          return undefined;
        } catch (error) {
          const result = toApiErrorResult(error, this.profileForm);
          this.error.set(result.message);
          return result.fieldErrors;
        }
      },
    });
  }
}
