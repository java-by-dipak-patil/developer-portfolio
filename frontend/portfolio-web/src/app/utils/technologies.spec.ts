import { splitTechnologies } from './technologies';

describe('splitTechnologies', () => {
  it('splits, trims and drops empty entries', () => {
    expect(splitTechnologies(' Java,Spring Boot , ,Angular,')).toEqual(['Java', 'Spring Boot', 'Angular']);
  });

  it('returns an empty list for null', () => {
    expect(splitTechnologies(null)).toEqual([]);
  });
});
