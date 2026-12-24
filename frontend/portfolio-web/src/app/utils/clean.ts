/**
 * Prepares form values for the API: trims text and turns empty strings into null,
 * so optional fields are stored as "not set" instead of "".
 */
export function clean<T extends object>(value: T): T {
  const result: Record<string, unknown> = {};
  for (const [key, field] of Object.entries(value)) {
    if (typeof field === 'string') {
      const trimmed = field.trim();
      result[key] = trimmed === '' ? null : trimmed;
    } else {
      result[key] = field;
    }
  }
  return result as T;
}

/** API value -> form value: null becomes '' so text inputs show empty. */
export function orEmpty(value: string | null | undefined): string {
  return value ?? '';
}
