import { DOCUMENT, Injectable, computed, effect, inject, signal } from '@angular/core';

export type Theme = 'light' | 'dark';

const STORAGE_KEY = 'theme';

/**
 * Light/dark theme. Follows the operating system setting until the user picks a theme
 * with toggle(); that choice is remembered in localStorage.
 *
 * How it works: the Material theme in styles.scss defines every colour as
 * light-dark(lightValue, darkValue). The browser picks one based on the CSS
 * `color-scheme` of <html>, so switching that single property re-colours the whole app.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  private readonly systemQuery = this.document.defaultView?.matchMedia('(prefers-color-scheme: dark)');

  /** The user's explicit choice, or null to follow the system. */
  private readonly chosen = signal<Theme | null>(readStoredTheme());
  private readonly system = signal<Theme>(this.systemQuery?.matches ? 'dark' : 'light');

  /** The theme currently shown. */
  readonly theme = computed<Theme>(() => this.chosen() ?? this.system());

  constructor() {
    // Keep following the OS if it switches (e.g. automatic dark mode at sunset)
    this.systemQuery?.addEventListener('change', event => this.system.set(event.matches ? 'dark' : 'light'));

    // Runs now and whenever theme() changes: apply it to <html>
    effect(() => {
      this.document.documentElement.style.colorScheme = this.theme();
    });
  }

  toggle(): void {
    const next: Theme = this.theme() === 'dark' ? 'light' : 'dark';
    this.chosen.set(next);
    try {
      localStorage.setItem(STORAGE_KEY, next);
    } catch {
      // Storage can be unavailable (private mode, blocked cookies): the toggle still works for this visit
    }
  }
}

function readStoredTheme(): Theme | null {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored === 'light' || stored === 'dark' ? stored : null;
  } catch {
    return null;
  }
}
