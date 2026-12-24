import { SchemaPath, disabled, validate } from '@angular/forms/signals';

/** Today as "yyyy-MM-dd" in the user's time zone (the same format date inputs and the API use). */
export function todayIso(): string {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

/**
 * Frontend twin of the API's @ValidDateRange: start not in the future, end not before start, and,
 * when an "ongoing" flag is given, end date disabled while ongoing and required otherwise.
 * Dates are "yyyy-MM-dd" strings, which compare correctly as plain text.
 */
export function dateRangeRules(
  start: SchemaPath<string>,
  end: SchemaPath<string>,
  options: {
    ongoing?: SchemaPath<boolean>;
    /** Shown in "End date is required unless …", e.g. "you still work here". */
    ongoingLabel?: string;
    startLabel?: string;
    endLabel?: string;
    /** Certifications may expire in the future. */
    allowFutureEnd?: boolean;
  } = {},
): void {
  const { ongoing, startLabel = 'the start date', endLabel = 'End date' } = options;

  validate(start, ({ value }) =>
    value() && value() > todayIso() ? { kind: 'future', message: 'Cannot be in the future' } : undefined
  );

  if (ongoing) {
    disabled(end, ({ valueOf }) => valueOf(ongoing));
  }

  validate(end, ({ value, valueOf }) => {
    if (ongoing && valueOf(ongoing)) {
      return undefined; // ignored while ongoing; sent to the API as null
    }
    const endValue = value();
    const startValue = valueOf(start);
    if (ongoing && !endValue) {
      return { kind: 'required', message: `${endLabel} is required unless ${options.ongoingLabel ?? 'ongoing'}` };
    }
    if (endValue && !options.allowFutureEnd && endValue > todayIso()) {
      return { kind: 'future', message: 'Cannot be in the future' };
    }
    if (endValue && startValue && endValue < startValue) {
      return { kind: 'order', message: `${endLabel} cannot be before ${startLabel}` };
    }
    return undefined;
  });
}
