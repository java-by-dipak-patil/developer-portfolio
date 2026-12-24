import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormField, ValidationError, email, form, maxLength, minLength, required, submit } from '@angular/forms/signals';
import { MatFormField, MatError, MatHint, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatProgressSpinner } from '@angular/material/progress-spinner';
import { PageHeader } from '../../components/page-header/page-header';
import { ContactService } from '../../services/contact.service';
import { ProfileService } from '../../services/profile.service';
import { ApiError, ContactRequest } from '../../models/contact';

const EMPTY_MESSAGE: ContactRequest = { name: '', email: '', subject: '', message: '', website: '' };

@Component({
  selector: 'app-contact',
  imports: [PageHeader, FormField, MatFormField, MatLabel, MatError, MatHint, MatInput, MatButton, MatIcon, MatProgressSpinner],
  templateUrl: './contact.html',
  styleUrl: './contact.scss',
})
export class Contact {
  private readonly contactService = inject(ContactService);
  protected readonly profile = inject(ProfileService).profile;

  /** The form's data lives in a plain signal; the form reads and writes it. */
  protected readonly model = signal<ContactRequest>({ ...EMPTY_MESSAGE });

  /** Validation rules mirror ContactRequest.java, so users see problems before the API does. */
  protected readonly contactForm = form(this.model, path => {
    required(path.name, { message: 'Please enter your name' });
    maxLength(path.name, 100, { message: 'Name cannot exceed 100 characters' });

    required(path.email, { message: 'Please enter your email' });
    email(path.email, { message: 'Please enter a valid email address' });
    maxLength(path.email, 254, { message: 'Email cannot exceed 254 characters' });

    maxLength(path.subject, 200, { message: 'Subject cannot exceed 200 characters' });

    required(path.message, { message: 'Please write a message' });
    minLength(path.message, 10, { message: 'Message must be at least 10 characters' });
    maxLength(path.message, 5000, { message: 'Message cannot exceed 5000 characters' });
  });

  protected readonly sent = signal(false);
  /** Problems that don't belong to one field: rate limit, server down. */
  protected readonly generalError = signal<string | null>(null);

  protected async onSubmit(event: Event): Promise<void> {
    event.preventDefault(); // stop the browser's own form submission (a full page reload)
    this.generalError.set(null);

    // submit() marks every field as touched (so errors show), and only runs the action if the form is valid
    await submit(this.contactForm, {
      action: async () => {
        try {
          await this.contactService.send(this.model());
          this.sent.set(true);
          return undefined;
        } catch (error) {
          return this.handleError(error);
        }
      },
    });
  }

  protected sendAnother(): void {
    this.model.set({ ...EMPTY_MESSAGE });
    this.contactForm().reset();
    this.sent.set(false);
  }

  /** Turns an API error into field errors (shown under the inputs) or a general message. */
  private handleError(error: unknown): ValidationError.WithFieldTree[] | undefined {
    if (!(error instanceof HttpErrorResponse)) {
      this.generalError.set('Something went wrong. Please try again.');
      return undefined;
    }

    if (error.status === 429) {
      const seconds = Number(error.headers.get('Retry-After')) || 3600;
      const minutes = Math.ceil(seconds / 60);
      this.generalError.set(`You've sent several messages already. Please try again in ${minutes} minute${minutes === 1 ? '' : 's'}.`);
      return undefined;
    }

    // 400 with fieldErrors: attach each message to its field, e.g. { email: "Email must be valid" }
    const fieldErrors = (error.error as ApiError | null)?.fieldErrors;
    if (error.status === 400 && fieldErrors) {
      return Object.entries(fieldErrors)
        .filter(([field]) => field in EMPTY_MESSAGE)
        .map(([field, message]) => ({
          fieldTree: this.contactForm[field as keyof ContactRequest],
          kind: 'server',
          message,
        }));
    }

    this.generalError.set(error.status === 0
      ? "Couldn't reach the server. Please check your connection and try again."
      : "Your message couldn't be sent. Please try again later.");
    return undefined;
  }
}
