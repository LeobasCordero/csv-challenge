import { describe, it, expect } from 'vitest';
import { API_BASE_URL, STORAGE_DIR, DEFAULT_FILE_SIZE_MB, DEFAULT_INVALID_RECORD_PERCENTAGE } from './appConstants';
import { ERROR_MESSAGES } from './errorConstants';

describe('Application Constants', () => {
  it('has valid default values for app constants', () => {
    expect(API_BASE_URL).toBeDefined();
    expect(STORAGE_DIR).toBe('.temp_storage');
    expect(DEFAULT_FILE_SIZE_MB).toBe(1024);
    expect(DEFAULT_INVALID_RECORD_PERCENTAGE).toBe(5);
  });

  it('contains valid user-facing error messages', () => {
    expect(ERROR_MESSAGES.STRATEGY_EXECUTION_FAILED).toContain('Unable to trigger');
    expect(ERROR_MESSAGES.JOB_CONTROL_FAILED).toContain('Command execution failed');
    expect(ERROR_MESSAGES.NETWORK_UNAVAILABLE).toContain('Network service unavailable');
  });
});
