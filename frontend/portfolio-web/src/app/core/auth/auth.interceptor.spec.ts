import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

function setup(loggedIn: boolean) {
  sessionStorage.clear();
  if (loggedIn) {
    sessionStorage.setItem('admin-session', JSON.stringify({ token: 'jwt-token', username: 'admin', expiresAt: Date.now() + 60_000 }));
  }
  TestBed.configureTestingModule({
    providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting(), provideRouter([])],
  });
  return { http: TestBed.inject(HttpClient), controller: TestBed.inject(HttpTestingController), auth: TestBed.inject(AuthService) };
}

describe('authInterceptor', () => {
  afterEach(() => TestBed.inject(HttpTestingController).verify());

  // [method, url, should the token be attached?] - mirrors the backend's SecurityConfig
  const cases: [string, string, boolean][] = [
    ['GET', '/api/skills', false], // public read: never send the token
    ['GET', '/api/profile', false],
    ['POST', '/api/skills', true], // admin write
    ['PUT', '/api/projects/1', true],
    ['DELETE', '/api/experience/1', true],
    ['GET', '/api/contact?status=NEW', true], // the inbox is admin-only
    ['PATCH', '/api/contact/1/status', true],
    ['POST', '/api/contact', false], // the public contact form
    ['POST', '/api/auth/login', false],
    ['GET', 'https://example.com/other', false], // never leak the token to other sites
  ];

  for (const [method, url, attach] of cases) {
    it(`${attach ? 'attaches' : 'does not attach'} the token to ${method} ${url}`, () => {
      const { http, controller } = setup(true);
      http.request(method, url, { body: {} }).subscribe();
      const request = controller.expectOne(url);
      expect(request.request.headers.get('Authorization')).toBe(attach ? 'Bearer jwt-token' : null);
      request.flush({});
    });
  }

  it('sends no token when logged out', () => {
    const { http, controller } = setup(false);
    http.post('/api/skills', {}).subscribe({ error: () => undefined });
    const request = controller.expectOne('/api/skills');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({}, { status: 401, statusText: 'Unauthorized' });
  });

  it('ends the session when an admin request comes back 401 (token expired or revoked)', async () => {
    const { http, controller, auth } = setup(true);
    const call = firstValueFrom(http.get('/api/contact'));
    controller.expectOne('/api/contact').flush({}, { status: 401, statusText: 'Unauthorized' });

    await expect(call).rejects.toBeTruthy();
    expect(auth.isLoggedIn()).toBe(false);
  });

  it('keeps the session for other errors, e.g. a 409 duplicate', async () => {
    const { http, controller, auth } = setup(true);
    const call = firstValueFrom(http.post('/api/skills', {}));
    controller.expectOne('/api/skills').flush({}, { status: 409, statusText: 'Conflict' });

    await expect(call).rejects.toBeTruthy();
    expect(auth.isLoggedIn()).toBe(true);
  });
});
