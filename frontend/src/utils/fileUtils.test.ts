import { describe, it, expect } from 'vitest';
import { formatBytes, formatDescriptiveTimestamp } from './fileUtils';

describe('fileUtils', () => {
  it('formats bytes correctly', () => {
    expect(formatBytes(0)).toBe('0 Bytes');
    expect(formatBytes(1024)).toBe('1 KB');
    expect(formatBytes(1048576)).toBe('1 MB');
  });

  it('formats descriptive timestamp matching pattern', () => {
    const timestamp = formatDescriptiveTimestamp(new Date('2026-07-19T17:07:00'));
    expect(timestamp).toMatch(/^\d{8}_\d{4}$/);
  });
});
