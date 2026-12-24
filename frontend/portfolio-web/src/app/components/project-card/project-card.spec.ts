import { TestBed } from '@angular/core/testing';
import { ProjectCard } from './project-card';
import { Project } from '../../models/project';

const project: Project = {
  id: 1,
  title: 'Developer Portfolio',
  description: 'This website.',
  technologies: 'Java, Spring Boot,  Angular ,',
  githubUrl: 'https://github.com/example/portfolio',
  liveUrl: null,
  imageUrl: null,
  createdAt: '2026-01-01T00:00:00',
};

describe('ProjectCard', () => {
  function render(value: Project): HTMLElement {
    const fixture = TestBed.createComponent(ProjectCard);
    fixture.componentRef.setInput('project', value);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  it('shows one chip per technology, trimmed and without empties', () => {
    const chips = [...render(project).querySelectorAll('mat-chip')].map(chip => chip.textContent?.trim());
    expect(chips).toEqual(['Java', 'Spring Boot', 'Angular']);
  });

  it('shows a gradient banner with initials when there is no image', () => {
    expect(render(project).querySelector('.banner')?.textContent?.trim()).toBe('DP');
  });

  it('only shows buttons for the links that exist', () => {
    const buttons = [...render(project).querySelectorAll('a[mat-button]')].map(a => a.textContent?.trim());
    expect(buttons).toEqual(['Code']);
  });
});
