import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormField, form, required, submit } from '@angular/forms/signals';
import { MatFormField, MatError, MatLabel, MatSuffix } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatProgressSpinner } from '@angular/material/progress-spinner';
import { AuthService } from '../../core/auth/auth.service';
import { toApiErrorResult } from '../../utils/api-errors';

@Component({
  selector: 'app-login',
  imports: [RouterLink, FormField, MatFormField, MatLabel, MatError, MatSuffix, MatInput, MatButton, MatIconButton,
            MatIcon, MatProgressSpinner],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly model = signal({ username: '', password: '' });
  protected readonly loginForm = form(this.model, path => {
    required(path.username, { message: 'Enter your username' });
    required(path.password, { message: 'Enter your password' });
  });

  protected readonly showPassword = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly expired = this.route.snapshot.queryParamMap.get('reason') === 'expired';

  constructor() {
    if (this.auth.isLoggedIn()) {
      void this.router.navigateByUrl('/admin');
    }
  }

  protected async onSubmit(event: Event): Promise<void> {
    event.preventDefault();
    this.error.set(null);

    await submit(this.loginForm, {
      action: async () => {
        try {
          await this.auth.login(this.model().username.trim(), this.model().password);
          // Back to the page the guard sent us away from, or the dashboard
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          await this.router.navigateByUrl(returnUrl?.startsWith('/admin') ? returnUrl : '/admin');
        } catch (error) {
          this.error.set(toApiErrorResult(error, this.loginForm).message ?? 'Login failed.');
        }
        return undefined;
      },
    });
  }
}
