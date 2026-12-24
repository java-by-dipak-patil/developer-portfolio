import { initials } from './initials';

describe('initials', () => {
  it('uses the first and last word', () => {
    expect(initials('Dipak P. Hiwarkar')).toBe('DH');
  });

  it('uses the first two letters of a single word', () => {
    expect(initials('Nafura')).toBe('NA');
  });

  it('skips punctuation-only words like dashes', () => {
    expect(initials('Nafura – Host-to-Host Payment Processing')).toBe('NP');
  });

  it('falls back to "?" for empty text', () => {
    expect(initials('   ')).toBe('?');
  });
});
