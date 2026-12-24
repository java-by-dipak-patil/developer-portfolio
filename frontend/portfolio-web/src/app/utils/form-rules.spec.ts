import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { form } from '@angular/forms/signals';
import { dateRangeRules, todayIso } from './form-rules';

function experienceForm(start: string, end: string, current: boolean) {
  return TestBed.runInInjectionContext(() =>
    form(signal({ startDate: start, endDate: end, currentlyWorking: current }), path =>
      dateRangeRules(path.startDate, path.endDate, { ongoing: path.currentlyWorking, ongoingLabel: 'you still work here' })
    )
  );
}

function certificationForm(issue: string, expiry: string) {
  return TestBed.runInInjectionContext(() =>
    form(signal({ issueDate: issue, expiryDate: expiry }), path =>
      dateRangeRules(path.issueDate, path.expiryDate, { startLabel: 'the issue date', endLabel: 'Expiry date', allowFutureEnd: true })
    )
  );
}

const messages = (errors: readonly { message?: string }[]) => errors.map(error => error.message);

describe('dateRangeRules', () => {
  it('accepts a finished job with a valid range', () => {
    const f = experienceForm('2021-01-10', '2023-03-31', false);
    expect(f().valid()).toBe(true);
  });

  it('requires an end date unless the job is current', () => {
    const f = experienceForm('2021-01-10', '', false);
    expect(messages(f.endDate().errors())).toEqual(['End date is required unless you still work here']);
  });

  it('accepts a current job without an end date, and disables the end date', () => {
    const f = experienceForm('2021-01-10', '', true);
    expect(f().valid()).toBe(true);
    expect(f.endDate().disabled()).toBe(true);
  });

  it('rejects an end date before the start date', () => {
    const f = experienceForm('2023-05-01', '2023-01-01', false);
    expect(messages(f.endDate().errors())).toEqual(['End date cannot be before the start date']);
  });

  it('rejects a start date in the future', () => {
    const f = experienceForm('2999-01-01', '', true);
    expect(messages(f.startDate().errors())).toEqual(['Cannot be in the future']);
  });

  it('lets certifications expire in the future, but not before they were issued', () => {
    expect(certificationForm('2025-01-01', '2999-01-01')().valid()).toBe(true);
    expect(messages(certificationForm('2025-01-01', '2024-01-01').expiryDate().errors()))
      .toEqual(['Expiry date cannot be before the issue date']);
  });

  it('formats today as yyyy-MM-dd', () => {
    expect(todayIso()).toMatch(/^\d{4}-\d{2}-\d{2}$/);
  });
});
