import React, { useState, useEffect } from 'react';
import { StrategyEnum, JobStatusEnum } from '../../enums/strategyEnum';
import { API_BASE_URL } from '../../constants/appConstants';
import { ERROR_MESSAGES } from '../../constants/errorConstants';
import { useToast } from '../common/ToastContext';
import { Play, Pause, RotateCcw, OctagonX, Zap, Gauge, RefreshCw } from 'lucide-react';

export interface JobState {
  jobId: string | null;
  strategy: StrategyEnum;
  fileName: string;
  status: JobStatusEnum;
  totalRecords: number;
  processedRecords: number;
  failedRecords: number;
  durationMs: number;
  rowsPerSec: number;
  mbPerSec: number;
}

interface OrchestratorScreenProps {
  activeJob: JobState;
  setActiveJob: React.Dispatch<React.SetStateAction<JobState>>;
}

export const OrchestratorScreen: React.FC<OrchestratorScreenProps> = ({ activeJob, setActiveJob }) => {
  const { addToast } = useToast();
  const [strategy, setStrategy] = useState<StrategyEnum>(StrategyEnum.STRATEGY_1_PG_COPY);
  const [fileName, setFileName] = useState<string>('');
  const [availableFiles, setAvailableFiles] = useState<string[]>([]);
  const [batchSize, setBatchSize] = useState<number>(10000);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);

  const loadAvailableFiles = async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/generator/files`);
      if (res.ok) {
        const files: string[] = await res.json();
        setAvailableFiles(files);
        if (files.length > 0 && !fileName) {
          setFileName(files[0]);
        }
      }
    } catch (err) {
      // Ignore initial load errors
    }
  };

  useEffect(() => {
    loadAvailableFiles();
  }, []);

  // Poll active job status when running or paused
  useEffect(() => {
    if (!activeJob.jobId || activeJob.status === JobStatusEnum.COMPLETED || activeJob.status === JobStatusEnum.CANCELLED || activeJob.status === JobStatusEnum.FAILED) {
      return;
    }

    const pollStatus = async () => {
      try {
        const res = await fetch(`${API_BASE_URL}/orchestrator/status/${activeJob.jobId}`);
        if (res.ok) {
          const data = await res.json();
          setActiveJob(prev => ({
            ...prev,
            status: data.status as JobStatusEnum,
            processedRecords: data.processedItems !== undefined ? data.processedItems : (data.processedRecords || prev.processedRecords),
            totalRecords: (data.totalItems !== undefined && data.totalItems > 0) ? data.totalItems : (data.totalRecords || prev.totalRecords),
            durationMs: data.durationMs !== undefined ? data.durationMs : prev.durationMs,
            rowsPerSec: data.throughputRowsPerSec !== undefined ? data.throughputRowsPerSec : prev.rowsPerSec,
            mbPerSec: data.throughputMbPerSec !== undefined ? data.throughputMbPerSec : prev.mbPerSec,
          }));

          if (data.status === JobStatusEnum.COMPLETED) {
            addToast('success', 'Job Completed', `Strategy finished successfully!`);
          }
        }
      } catch (err) {
        // Suppress poll errors
      }
    };

    // Run poll immediately on mount/return to screen
    pollStatus();

    const interval = setInterval(pollStatus, 1500);

    return () => clearInterval(interval);
  }, [activeJob.jobId, activeJob.status, addToast, setActiveJob]);

  const handleExecute = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsSubmitting(true);
    try {
      const res = await fetch(`${API_BASE_URL}/orchestrator/execute`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          strategyName: strategy,
          targetFileName: fileName,
          batchSize: batchSize,
        }),
      });

      if (!res.ok) {
        throw new Error('Failed to start strategy execution');
      }

      const data = await res.json();
      setActiveJob({
        jobId: data.jobId,
        strategy,
        fileName,
        status: JobStatusEnum.PROCESSING,
        totalRecords: data.totalRecords || 582542,
        processedRecords: 0,
        failedRecords: 0,
        durationMs: 0,
        rowsPerSec: 0,
        mbPerSec: 0,
      });

      addToast('info', 'Job Started', `Execution launched for strategy ${strategy}`);
    } catch (err: any) {
      addToast('error', 'Execution Error', err.message || ERROR_MESSAGES.STRATEGY_EXECUTION_FAILED);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleControlAction = async (action: 'PAUSE' | 'RESUME' | 'CANCEL') => {
    if (!activeJob.jobId) return;

    try {
      const res = await fetch(`${API_BASE_URL}/processing/control/${activeJob.jobId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ action }),
      });

      if (!res.ok) {
        throw new Error(`Failed to send ${action} command`);
      }

      const newStatus = action === 'PAUSE' ? JobStatusEnum.PAUSED : action === 'RESUME' ? JobStatusEnum.PROCESSING : JobStatusEnum.CANCELLED;
      setActiveJob(prev => ({ ...prev, status: newStatus }));
      addToast(action === 'CANCEL' ? 'warning' : 'info', `Job ${action}d`, `Sent ${action} signal to active job.`);
    } catch (err: any) {
      addToast('error', 'Control Error', err.message || ERROR_MESSAGES.JOB_CONTROL_FAILED);
    }
  };

  const progressPercentage = activeJob.totalRecords > 0 
    ? Math.min(100, Math.round((activeJob.processedRecords / activeJob.totalRecords) * 100))
    : 0;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      <div className="grid-2">
        {/* Strategy Selector & Trigger Card */}
        <div className="card">
          <div className="card-title">
            <Zap className="text-cyan-500" size={20} />
            <span>Launch Benchmark Strategy</span>
          </div>

          <form onSubmit={handleExecute} style={{ marginTop: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Core Strategy</label>
              <select 
                className="form-select"
                value={strategy}
                onChange={e => setStrategy(e.target.value as StrategyEnum)}
              >
                <option value={StrategyEnum.STRATEGY_1_PG_COPY}>Strategy 1: Concurrent Mapped pg_copy</option>
                <option value={StrategyEnum.STRATEGY_2_VIRTUAL_THREADS}>Strategy 2: Virtual Threads Parallel Batching</option>
                <option value={StrategyEnum.STRATEGY_3_REDPANDA}>Strategy 3: Redpanda Event Producer-Consumer</option>
              </select>
            </div>

            <div className="form-group">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.4rem' }}>
                <label className="form-label" style={{ marginBottom: 0 }}>Target Dataset File</label>
                <button
                  type="button"
                  onClick={loadAvailableFiles}
                  style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', fontSize: '0.8rem' }}
                >
                  <RefreshCw size={14} /> Refresh List
                </button>
              </div>

              {availableFiles.length > 0 ? (
                <select
                  className="form-select"
                  value={fileName}
                  onChange={e => setFileName(e.target.value)}
                  required
                >
                  {availableFiles.map(file => (
                    <option key={file} value={file}>
                      {file}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type="text"
                  className="form-input"
                  value={fileName}
                  onChange={e => setFileName(e.target.value)}
                  placeholder="e.g. dataset_10MB_COMPLETED_20260720_1515.csv"
                  required
                />
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Batch Size (Records)</label>
              <input
                type="number"
                className="form-input"
                value={batchSize}
                onChange={e => setBatchSize(Number(e.target.value))}
                min={100}
                max={100000}
              />
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={isSubmitting || !fileName}>
              <Play size={18} />
              <span>{isSubmitting ? 'Starting...' : 'Execute Core Strategy'}</span>
            </button>
          </form>
        </div>

        {/* Strategy Capabilities Overview */}
        <div className="card">
          <div className="card-title">
            <Gauge className="text-indigo-500" size={20} />
            <span>Strategy Features & Architecture</span>
          </div>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', display: 'flex', flexDirection: 'column', gap: '0.75rem', marginTop: '1rem' }}>
            <div style={{ padding: '0.75rem', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)' }}>
              <strong>Strategy 1 (pg_copy):</strong> Direct PostgreSQL binary STDIN streaming via MappedByteBuffer. Highest throughput for single-node database imports.
            </div>
            <div style={{ padding: '0.75rem', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)' }}>
              <strong>Strategy 2 (Virtual Threads):</strong> Project Loom lightweight thread batching using JDBC batch inserts. Excellent concurrency with zero OS thread thrashing.
            </div>
            <div style={{ padding: '0.75rem', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)' }}>
              <strong>Strategy 3 (Redpanda):</strong> Event streaming producer chunking to Kafka-compatible topic + parallel consumer worker ingestion with offsets.
            </div>
          </div>
        </div>
      </div>

      {/* Active Job Telemetry Dashboard */}
      {activeJob.jobId && (
        <div className="card" style={{ borderLeft: '4px solid var(--accent-cyan)' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
            <div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>ACTIVE JOB TELEMETRY</div>
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Job ID: {activeJob.jobId}</h3>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>File: {activeJob.fileName} ({activeJob.strategy})</div>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <span className={`badge badge-${activeJob.status.toLowerCase()}`}>{activeJob.status}</span>
              
              {/* Interactive Pause/Resume/Cancel buttons */}
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                {activeJob.status === JobStatusEnum.PROCESSING && (
                  <button onClick={() => handleControlAction('PAUSE')} className="btn btn-amber" style={{ padding: '0.4rem 0.8rem' }} title="Pause Job">
                    <Pause size={16} /> Pause
                  </button>
                )}

                {activeJob.status === JobStatusEnum.PAUSED && (
                  <button onClick={() => handleControlAction('RESUME')} className="btn btn-emerald" style={{ padding: '0.4rem 0.8rem' }} title="Resume Job">
                    <RotateCcw size={16} /> Resume
                  </button>
                )}

                {(activeJob.status === JobStatusEnum.PROCESSING || activeJob.status === JobStatusEnum.PAUSED) && (
                  <button onClick={() => handleControlAction('CANCEL')} className="btn btn-rose" style={{ padding: '0.4rem 0.8rem' }} title="Cancel Job">
                    <OctagonX size={16} /> Cancel
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Progress Bar */}
          <div style={{ marginBottom: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.4rem', fontWeight: 600 }}>
              <span>Job Progress</span>
              <span>{progressPercentage}% ({activeJob.processedRecords.toLocaleString()} / {activeJob.totalRecords.toLocaleString()} rows)</span>
            </div>
            <div className="progress-bar-bg">
              <div className="progress-bar-fill" style={{ width: `${progressPercentage}%` }}></div>
            </div>
          </div>

          {/* Live Metric Counters */}
          <div className="grid-4">
            <div style={{ background: 'var(--bg-secondary)', padding: '1rem', borderRadius: 'var(--radius-md)' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>THROUGHPUT (ROWS/SEC)</div>
              <div style={{ fontSize: '1.4rem', fontWeight: 700, color: 'var(--accent-cyan)' }}>
                {activeJob.rowsPerSec > 0 ? activeJob.rowsPerSec.toLocaleString() : '---'}
              </div>
            </div>

            <div style={{ background: 'var(--bg-secondary)', padding: '1rem', borderRadius: 'var(--radius-md)' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>BANDWIDTH (MB/SEC)</div>
              <div style={{ fontSize: '1.4rem', fontWeight: 700, color: 'var(--accent-indigo)' }}>
                {activeJob.mbPerSec > 0 ? activeJob.mbPerSec.toFixed(2) : '---'}
              </div>
            </div>

            <div style={{ background: 'var(--bg-secondary)', padding: '1rem', borderRadius: 'var(--radius-md)' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>ELAPSED DURATION</div>
              <div style={{ fontSize: '1.4rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>
                {(activeJob.durationMs / 1000).toFixed(1)}s
              </div>
            </div>

            <div style={{ background: 'var(--bg-secondary)', padding: '1rem', borderRadius: 'var(--radius-md)' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>FAILED RECORDS</div>
              <div style={{ fontSize: '1.4rem', fontWeight: 700, color: activeJob.failedRecords > 0 ? 'var(--accent-rose)' : 'var(--text-primary)' }}>
                {activeJob.failedRecords}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
