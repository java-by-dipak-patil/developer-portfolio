import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { AuthService } from './auth.service';

const STORAGE_KEY = 'admin-session';

function setup(): { auth: AuthService; http: HttpTestingController } {
  TestBed.configureTestingModule({
    providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
  });
  return { auth: TestBed.inject(AuthService), http: TestBed.inject(HttpTestingController) };
}

describe('AuthService', () => {
  beforeEach(() => sessionStorage.clear());
  afterEach(() => vi.useRealTimers());

  it('starts logged out', () => {
    expect(setup().auth.isLoggedIn()).toBe(false);
  });

  it('logs in: posts the credentials, keeps the token and stores the session for refreshes', async () => {
    const { auth, http } = setup();

    const login = auth.login('admin', 'secret-password');
    const request = http.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ username: 'admin', password: 'secret-password' });
    request.flush({ accessToken: 'jwt-token', tokenType: 'Bearer', expiresIn: 3600 });
    await login;

    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.token()).toBe('jwt-token');
    expect(auth.username()).toBe('admin');
    expect(JSON.parse(sessionStorage.getItem(STORAGE_KEY)!).token).toBe('jwt-token');
  });

  it('stays logged out when the credentials are wrong', async () => {
    const { auth, http } = setup();

    const login = auth.login('admin', 'wrong');
    http.expectOne('/api/auth/login').flush({ message: 'Invalid username or password' }, { status: 401, statusText: 'Unauthorized' });

    await expect(login).rejects.toBeTruthy();
    expect(auth.isLoggedIn()).toBe(false);
  });

  it('restores a stored session after a page refresh', () => {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify({ token: 't', username: 'admin', expiresAt: Date.now() + 60_000 }));
    expect(setup().auth.isLoggedIn()).toBe(true);
  });

  it('ignores a stored session that has already expired', () => {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify({ token: 't', username: 'admin', expiresAt: Date.now() - 1 }));
    expect(setup().auth.isLoggedIn()).toBe(false);
  });

  it('logs out: clears the token and the stored session', async () => {
    const { auth, http } = setup();
    const login = auth.login('admin', 'secret-password');
    http.expectOne('/api/auth/login').flush({ accessToken: 'jwt-token', tokenType: 'Bearer', expiresIn: 3600 });
    await login;

    auth.logout();

    expect(auth.isLoggedIn()).toBe(false);
    expect(sessionStorage.getItem(STORAGE_KEY)).toBeNull();
  });

  it('logs out automatically when the token expires', async () => {
    vi.useFakeTimers();
    const { auth, http } = setup();
    const login = auth.login('admin', 'secret-password');
    http.expectOne('/api/auth/login').flush({ accessToken: 'jwt-token', tokenType: 'Bearer', expiresIn: 60 });
    await login;
    TestBed.tick(); // run the effect that schedules the expiry timer

    vi.advanceTimersByTime(59_000);
    expect(auth.isLoggedIn()).toBe(true);
    vi.advanceTimersByTime(2_000);
    expect(auth.isLoggedIn()).toBe(false);
  });
});
