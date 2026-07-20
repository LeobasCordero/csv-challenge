/**
 * Centralized user-facing error message constants for the frontend application.
 */
export const ERROR_MESSAGES = {
  STRATEGY_EXECUTION_FAILED: 'Unable to trigger backend strategy execution.',
  JOB_CONTROL_FAILED: 'Command execution failed for active job.',
  ALTERNATIVE_STRATEGY_FAILED: 'Error triggering alternative technique strategy execution.',
  HISTORY_FETCH_FAILED: 'Unable to load execution history entries from server.',
  GENERATOR_FAILED: 'Error triggering dataset generator task.',
  DEDUPLICATION_FAILED: 'Error performing deduplication on target dataset.',
  AI_QUERY_FAILED: 'Error executing query via AI assistant.',
  DATABASE_FETCH_FAILED: 'Error fetching records from PostgreSQL database.',
  LOGS_FETCH_FAILED: 'Error fetching application log entries.',
  REDPANDA_METRICS_FAILED: 'Error fetching Redpanda stream telemetry.',
  NETWORK_UNAVAILABLE: 'Network service unavailable. Please verify backend connection.',
};
