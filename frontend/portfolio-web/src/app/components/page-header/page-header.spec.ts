import { TestBed } from '@angular/core/testing';
import { PageHeader } from './page-header';

describe('PageHeader', () => {
  it('renders the title and the optional subtitle', () => {
    const fixture = TestBed.createComponent(PageHeader);
    fixture.componentRef.setInput('title', 'Skills');
    fixture.componentRef.setInput('subtitle', 'What I work with');
    fixture.detectChanges();

    const element: HTMLElement = fixture.nativeElement;
    expect(element.querySelector('h1')?.textContent).toBe('Skills');
    expect(element.querySelector('.subtitle')?.textContent).toBe('What I work with');
  });

  it('leaves out the subtitle when none is given', () => {
    const fixture = TestBed.createComponent(PageHeader);
    fixture.componentRef.setInput('title', 'Projects');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.subtitle')).toBeNull();
  });
});
