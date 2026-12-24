import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Resource, signal } from '@angular/core';
import { LoadState } from './load-state';

/** Minimal stand-in for an httpResource, with signals the test can change. */
function fakeResource(state: { loading?: boolean; error?: Error; value?: unknown }) {
  return {
    isLoading: signal(state.loading ?? false),
    error: signal(state.error),
    hasValue: () => state.value !== undefined,
    value: signal(state.value),
  } as unknown as Resource<unknown>;
}

describe('LoadState', () => {
  let fixture: ComponentFixture<LoadState>;

  function render(resource: Resource<unknown>, what = 'skills'): HTMLElement {
    fixture = TestBed.createComponent(LoadState);
    fixture.componentRef.setInput('resource', resource);
    fixture.componentRef.setInput('what', what);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  it('shows a spinner while the first load is in progress', () => {
    const element = render(fakeResource({ loading: true }));
    expect(element.querySelector('mat-progress-spinner')).not.toBeNull();
  });

  it('shows an error message naming what failed', () => {
    const element = render(fakeResource({ error: new Error('boom') }), 'projects');
    expect(element.textContent).toContain("Couldn't load projects");
    expect(element.querySelector('[role="alert"]')).not.toBeNull();
  });

  it('shows nothing once data has loaded', () => {
    const element = render(fakeResource({ value: { content: [] } }));
    expect(element.textContent?.trim()).toBe('');
  });

  it('keeps showing existing data instead of a spinner while reloading', () => {
    const element = render(fakeResource({ loading: true, value: { content: [] } }));
    expect(element.querySelector('mat-progress-spinner')).toBeNull();
  });
});
