import { clean, orEmpty } from './clean';

describe('clean', () => {
  it('trims text and turns empty strings into null, leaving other values alone', () => {
    expect(clean({ name: '  Java ', note: '   ', years: 3, current: false, end: null }))
      .toEqual({ name: 'Java', note: null, years: 3, current: false, end: null });
  });
});

describe('orEmpty', () => {
  it('turns null and undefined into an empty string for text inputs', () => {
    expect(orEmpty(null)).toBe('');
    expect(orEmpty(undefined)).toBe('');
    expect(orEmpty('Pune')).toBe('Pune');
  });
});
