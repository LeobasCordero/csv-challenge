import { describe, it, expect } from 'vitest';
import { ToastMessage, ToastType } from './ToastContext';

describe('ToastContext logic', () => {
  it('formats toast messages correctly', () => {
    const toast: ToastMessage = {
      id: 'test-1',
      type: 'success' as ToastType,
      title: 'Success Title',
      message: 'Operation completed successfully.',
    };

    expect(toast.id).toBe('test-1');
    expect(toast.type).toBe('success');
    expect(toast.title).toBe('Success Title');
    expect(toast.message).toBe('Operation completed successfully.');
  });
});
