import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.style.colorScheme = '';
  });

  it('uses a theme saved on a previous visit', () => {
    localStorage.setItem('theme', 'dark');
    expect(TestBed.inject(ThemeService).theme()).toBe('dark');
  });

  it('ignores an invalid saved value', () => {
    localStorage.setItem('theme', 'purple');
    expect(['light', 'dark']).toContain(TestBed.inject(ThemeService).theme());
  });

  it('toggles, remembers the choice and applies it to <html>', () => {
    localStorage.setItem('theme', 'light');
    const service = TestBed.inject(ThemeService);

    service.toggle();
    TestBed.tick(); // run the effect that writes color-scheme

    expect(service.theme()).toBe('dark');
    expect(localStorage.getItem('theme')).toBe('dark');
    expect(document.documentElement.style.colorScheme).toBe('dark');
  });
});
