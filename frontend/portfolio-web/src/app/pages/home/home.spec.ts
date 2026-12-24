import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Home } from './home';

const page = (content: object[]) => ({ content, page: 0, size: 100, totalElements: content.length, totalPages: 1, first: true, last: true });

describe('Home', () => {
  async function render() {
    TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
    TestBed.tick(); // let the httpResources send their requests
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/profile').flush({
      fullName: 'Dipak P. Hiwarkar', headline: 'Java Developer', location: 'Pune, India',
      bio: 'First paragraph.\n\nSecond paragraph.', email: null, photoUrl: null, resumeUrl: null,
      githubUrl: 'https://github.com/example', linkedinUrl: null, websiteUrl: null, updatedAt: '2026-01-01T00:00:00',
    });
    http.expectOne(request => request.url.startsWith('/api/experience')).flush(page([
      // Two finished jobs with a one-year gap between them: 1 + 1.5 = 2.5 years worked
      { id: 1, companyName: 'Acme', jobTitle: 'Developer', startDate: '2018-01-01', endDate: '2019-01-01', currentlyWorking: false },
      { id: 2, companyName: 'Beta', jobTitle: 'Developer', startDate: '2020-01-01', endDate: '2021-07-01', currentlyWorking: false },
    ]));
    http.expectOne(request => request.url.startsWith('/api/projects')).flush(page([]));
    http.expectOne(request => request.url.startsWith('/api/skills')).flush(page([{ id: 1, name: 'Java', category: 'BACKEND', proficiency: 5 }]));

    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the profile in the hero', async () => {
    const element = await render();
    expect(element.querySelector('h1')?.textContent).toContain('Dipak P. Hiwarkar');
    expect(element.querySelector('.intro')?.textContent).toBe('First paragraph.');
    expect(element.querySelector('.avatar-initials')?.textContent?.trim()).toBe('DH');
  });

  it('counts years of experience without the gap between jobs', async () => {
    const stats = [...(await render()).querySelectorAll('.stat')].map(stat =>
      `${stat.querySelector('.stat-value')?.textContent} ${stat.querySelector('.stat-label')?.textContent}`);
    // 2.5 years worked (not 3.5 from first start to last end) -> "2+"
    expect(stats).toContain('2+ Years of experience');
    expect(stats).toContain('2 Companies');
    expect(stats).toContain('1 Technologies');
  });

  it('hides stats that would be zero', async () => {
    const stats = [...(await render()).querySelectorAll('.stat-label')].map(label => label.textContent);
    expect(stats).not.toContain('Projects');
  });
});
