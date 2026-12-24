import { Injectable, computed, effect, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { TokenResponse } from '../../models/auth';

interface Session {
  token: string;
  username: string;
  expiresAt: number; // epoch millis
}

const STORAGE_KEY = 'admin-session';

/**
 * Admin login state. The JWT lives in sessionStorage: it survives a page refresh,
 * but is cleared when the tab closes, and the session ends when the token expires (1 hour).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly session = signal<Session | null>(readStoredSession());

  readonly isLoggedIn = computed(() => this.session() !== null);
  readonly username = computed(() => this.session()?.username ?? null);
  readonly token = computed(() => this.session()?.token ?? null);

  constructor() {
    // Log out automatically the moment the token expires
    effect(onCleanup => {
      const session = this.session();
      if (session) {
        const timer = setTimeout(() => this.logout('expired'), Math.max(0, session.expiresAt - Date.now()));
        onCleanup(() => clearTimeout(timer));
      }
    });
  }

  async login(username: string, password: string): Promise<void> {
    const response = await firstValueFrom(
      this.http.post<TokenResponse>('/api/auth/login', { username, password })
    );
    const session: Session = {
      token: response.accessToken,
      username,
      expiresAt: Date.now() + response.expiresIn * 1000,
    };
    this.session.set(session);
    try {
      sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    } catch {
      // Storage unavailable: the session still works until the page is reloaded
    }
  }

  /** Clears the session. On an admin page, also returns to the login page. */
  logout(reason?: 'expired'): void {
    this.session.set(null);
    try {
      sessionStorage.removeItem(STORAGE_KEY);
    } catch {
      // nothing to clean up
    }
    if (this.router.url.startsWith('/admin')) {
      void this.router.navigate(['/admin/login'], { queryParams: reason ? { reason } : {} });
    }
  }
}

function readStoredSession(): Session | null {
  try {
    const session = JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? 'null') as Session | null;
    return session && session.expiresAt > Date.now() ? session : null;
  } catch {
    return null;
  }
}
