import { PacePipe } from './pace.pipe';

describe('PacePipe', () => {
  const pipe = new PacePipe();

  it('converts meters per second to minutes per kilometer', () => {
    expect(pipe.transform(3.3333333)).toBe('05:00 min/km');
  });

  it('rounds to the nearest second', () => {
    expect(pipe.transform(2.5)).toBe('06:40 min/km');
  });

  it('uses a placeholder for missing or invalid speeds', () => {
    expect(pipe.transform(null)).toBe('—');
    expect(pipe.transform(Number.NaN)).toBe('—');
    expect(pipe.transform(0)).toBe('—');
    expect(pipe.transform(-1)).toBe('—');
  });
});
