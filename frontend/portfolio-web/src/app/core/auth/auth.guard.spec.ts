import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { authGuard } from './auth.guard';

function runGuard(loggedIn: boolean, url: string) {
  sessionStorage.clear();
  if (loggedIn) {
    sessionStorage.setItem('admin-session', JSON.stringify({ token: 't', username: 'admin', expiresAt: Date.now() + 60_000 }));
  }
  TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
  return TestBed.runInInjectionContext(() =>
    authGuard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot)
  );
}

describe('authGuard', () => {
  it('lets a logged-in admin through', () => {
    expect(runGuard(true, '/admin/skills')).toBe(true);
  });

  it('sends visitors to the login page and remembers where they were going', () => {
    const result = runGuard(false, '/admin/skills') as UrlTree;
    expect(result.toString()).toBe('/admin/login?returnUrl=%2Fadmin%2Fskills');
  });
});
