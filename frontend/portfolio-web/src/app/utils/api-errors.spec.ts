import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { form } from '@angular/forms/signals';
import { toApiErrorResult } from './api-errors';

function skillForm() {
  return TestBed.runInInjectionContext(() => form(signal({ name: '', category: 'BACKEND' })));
}

function apiError(status: number, body: object | null, headers: Record<string, string> = {}) {
  return new HttpErrorResponse({ status, error: body, headers: new HttpHeaders(headers) });
}

describe('toApiErrorResult', () => {
  it('places 400 fieldErrors under the matching inputs', () => {
    const f = skillForm();
    const result = toApiErrorResult(apiError(400, { message: 'Validation failed', fieldErrors: { name: 'Name is required' } }), f);

    expect(result.message).toBeNull();
    expect(result.fieldErrors).toEqual([{ fieldTree: f.name, kind: 'server', message: 'Name is required' }]);
  });

  it('reports field errors it cannot place as a general message', () => {
    const result = toApiErrorResult(apiError(400, { message: 'Validation failed', fieldErrors: { unknown: 'x' } }), skillForm());
    expect(result.message).toBe('Validation failed');
  });

  it('puts a 409 conflict under the given field', () => {
    const f = skillForm();
    const result = toApiErrorResult(apiError(409, { message: "A skill named 'Java' already exists" }), f, { conflictField: 'name' });
    expect(result.fieldErrors[0].fieldTree).toBe(f.name);
    expect(result.fieldErrors[0].message).toBe("A skill named 'Java' already exists");
  });

  it('turns 429 Retry-After seconds into minutes', () => {
    const result = toApiErrorResult(apiError(429, { message: 'Too many' }, { 'Retry-After': '90' }), skillForm());
    expect(result.message).toBe('Too many attempts. Please try again in 2 minutes.');
  });

  it('explains a network failure', () => {
    expect(toApiErrorResult(apiError(0, null), skillForm()).message).toContain("Couldn't reach the server");
  });

  it('falls back to the API message, then a generic one', () => {
    expect(toApiErrorResult(apiError(500, { message: 'An unexpected error occurred' }), skillForm()).message)
      .toBe('An unexpected error occurred');
    expect(toApiErrorResult(new Error('not http'), skillForm()).message).toBe('Something went wrong. Please try again.');
  });
});
