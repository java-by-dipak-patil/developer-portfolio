import { HttpErrorResponse } from '@angular/common/http';
import { FieldTree, ValidationError } from '@angular/forms/signals';
import { ApiError } from '../models/contact';

export interface ApiErrorResult {
  /** Errors to show under specific inputs: return these from a submit() action. */
  fieldErrors: ValidationError.WithFieldTree[];
  /** A message that doesn't belong to one field (rate limit, server down, ...), or null. */
  message: string | null;
}

/**
 * Turns an API error into form errors, following the API's ErrorResponse format:
 * 400 fieldErrors -> under each input; 409 -> under `conflictField` if given; everything else -> a message.
 */
export function toApiErrorResult<T extends object>(
  error: unknown,
  form: FieldTree<T>,
  options: { conflictField?: keyof T & string } = {},
): ApiErrorResult {
  if (!(error instanceof HttpErrorResponse)) {
    return { fieldErrors: [], message: 'Something went wrong. Please try again.' };
  }

  const body = error.error as ApiError | null;
  const fields = form as unknown as Record<string, FieldTree<unknown> | undefined>;
  const onField = (field: string, message: string) =>
    fields[field] ? [{ fieldTree: fields[field]!, kind: 'server', message }] : [];

  if (error.status === 400 && body?.fieldErrors) {
    const fieldErrors = Object.entries(body.fieldErrors).flatMap(([field, message]) => onField(field, message));
    // Field-level errors we can't place (unknown field) still need to reach the user
    const unplaced = Object.keys(body.fieldErrors).filter(field => !fields[field]);
    return { fieldErrors, message: unplaced.length ? body.message : null };
  }

  if (error.status === 409 && options.conflictField && body?.message) {
    return { fieldErrors: onField(options.conflictField, body.message), message: null };
  }

  if (error.status === 429) {
    const minutes = Math.ceil((Number(error.headers.get('Retry-After')) || 3600) / 60);
    return { fieldErrors: [], message: `Too many attempts. Please try again in ${minutes} minute${minutes === 1 ? '' : 's'}.` };
  }

  if (error.status === 0) {
    return { fieldErrors: [], message: "Couldn't reach the server. Please check your connection and try again." };
  }

  return { fieldErrors: [], message: body?.message ?? 'Something went wrong. Please try again.' };
}
