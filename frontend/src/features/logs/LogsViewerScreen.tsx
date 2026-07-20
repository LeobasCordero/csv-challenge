import React, { useEffect, useState } from 'react';
import { API_BASE_URL } from '../../constants/appConstants';
import { FileText, Filter, Trash2, RefreshCw } from 'lucide-react';

interface LogEntry {
  id: string;
  timestamp: string;
  level: string;
  loggerName: string;
  message: string;
}

export const LogsViewerScreen: React.FC = () => {
  const [logs, setLogs] = useState<LogEntry[]>([]);
  const [levelFilter, setLevelFilter] = useState<string>('ALL');
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const fetchLogs = async () => {
    setIsLoading(true);
    try {
      const url = levelFilter !== 'ALL' ? `${API_BASE_URL}/logs?level=${levelFilter}` : `${API_BASE_URL}/logs`;
      const res = await fetch(url);
      if (res.ok) {
        const data = await res.json();
        setLogs(data || []);
      }
    } catch {
      // Suppress fetch errors
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchLogs();
  }, [levelFilter]);

  const getLevelBadgeClass = (level: string) => {
    switch (level.toUpperCase()) {
      case 'ERROR': return 'badge-failed';
      case 'WARN': return 'badge-paused';
      default: return 'badge-processing';
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
          <div className="card-title" style={{ margin: 0 }}>
            <FileText className="text-cyan-500" size={20} />
            <span>Real-Time Application Log Telemetry</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Filter size={16} className="text-muted" />
              <select
                className="form-select"
                value={levelFilter}
                onChange={e => setLevelFilter(e.target.value)}
                style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}
              >
                <option value="ALL">ALL LEVELS</option>
                <option value="INFO">INFO ONLY</option>
                <option value="WARN">WARN ONLY</option>
                <option value="ERROR">ERROR ONLY</option>
              </select>
            </div>

            <button onClick={fetchLogs} className="btn btn-outline" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}>
              <RefreshCw size={14} className={isLoading ? 'animate-spin' : ''} /> Refresh
            </button>

            <button onClick={() => setLogs([])} className="btn btn-outline" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}>
              <Trash2 size={14} /> Clear
            </button>
          </div>
        </div>

        {/* Terminal Log Console View */}
        <div 
          style={{ 
            marginTop: '1.5rem', 
            background: 'var(--bg-secondary)', 
            borderRadius: 'var(--radius-md)', 
            border: '1px solid var(--border-color)', 
            padding: '1rem',
            fontFamily: 'Consolas, Monaco, "Courier New", monospace',
            fontSize: '0.85rem',
            maxHeight: '520px',
            overflowY: 'auto',
            display: 'flex',
            flexDirection: 'column',
            gap: '0.4rem'
          }}
        >
          {logs.length === 0 ? (
            <div style={{ color: 'var(--text-muted)', textAlign: 'center', padding: '2rem' }}>
              No log entries match the current filter criteria.
            </div>
          ) : (
            logs.map(log => (
              <div key={log.id} style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', lineHeight: '1.4' }}>
                <span style={{ color: 'var(--text-muted)', whiteSpace: 'nowrap' }}>[{log.timestamp}]</span>
                <span className={`badge ${getLevelBadgeClass(log.level)}`} style={{ fontSize: '0.65rem', padding: '0.1rem 0.4rem' }}>
                  {log.level}
                </span>
                <span style={{ color: 'var(--accent-cyan)', fontWeight: 600, whiteSpace: 'nowrap' }}>
                  {log.loggerName}:
                </span>
                <span style={{ color: 'var(--text-primary)', wordBreak: 'break-all' }}>
                  {log.message}
                </span>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};
