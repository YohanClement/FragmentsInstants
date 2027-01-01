import { DurationPipe } from './duration-pipe';

describe('DurationPipe', () => {
  it('create an instance', () => {
    const pipe = new DurationPipe();
    expect(pipe).toBeTruthy();
  });

  it('should show min and h', () => {
    const pipe = new DurationPipe();
    expect(pipe.transform(null)).toBe('');
    expect(pipe.transform(0)).toBe('0 min');
    expect(pipe.transform(5)).toBe('5 min');
    expect(pipe.transform(120)).toBe('2 h');
    expect(pipe.transform(125)).toBe('2 h 05');
  });
});
