import React, { useEffect, useState } from 'react';
import { API_BASE_URL } from '../../constants/appConstants';
import { ERROR_MESSAGES } from '../../constants/errorConstants';
import { StrategyEnum } from '../../enums/strategyEnum';
import { useToast } from '../common/ToastContext';
import { History, RefreshCw } from 'lucide-react';

interface HistoryItem {
  id: string;
  strategyName: string;
  fileName: string;
  totalRecords: number;
  successCount: number;
  failedCount: number;
  durationMs: number;
  status: string;
  executedAt: string;
}

export const ExecutionHistoryScreen: React.FC = () => {
  const { addToast } = useToast();
  const [historyList, setHistoryList] = useState<HistoryItem[]>([]);
  const [selectedStrategy, setSelectedStrategy] = useState<string>('ALL');
  const [searchTerm, setSearchTerm] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const fetchHistory = async () => {
    setIsLoading(true);
    try {
      const url = selectedStrategy !== 'ALL' 
        ? `${API_BASE_URL}/history?strategy=${selectedStrategy}`
        : `${API_BASE_URL}/history`;

      const res = await fetch(url);
      if (!res.ok) {
        throw new Error('Failed to fetch execution history');
      }

      const data = await res.json();
      setHistoryList(data || []);
    } catch (err: any) {
      addToast('error', 'History Error', err.message || ERROR_MESSAGES.HISTORY_FETCH_FAILED);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchHistory();
  }, [selectedStrategy]);

  const [currentPage, setCurrentPage] = useState<number>(1);
  const itemsPerPage = 20;

  useEffect(() => {
    setCurrentPage(1);
  }, [searchTerm, selectedStrategy]);

  const filteredList = historyList.filter(item => 
    item.fileName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    item.id.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const totalPages = Math.ceil(filteredList.length / itemsPerPage);
  const paginatedList = filteredList.slice((currentPage - 1) * itemsPerPage, currentPage * itemsPerPage);

  const totalRuns = historyList.length;
  const totalRecordsProcessed = historyList.reduce((acc, curr) => acc + (curr.totalRecords || 0), 0);
  const avgDuration = totalRuns > 0 
    ? (historyList.reduce((acc, curr) => acc + (curr.durationMs || 0), 0) / totalRuns / 1000).toFixed(2)
    : '0.00';

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Metric Cards Summary */}
      <div className="grid-4">
        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>TOTAL EXECUTION RUNS</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-cyan)' }}>{totalRuns}</div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>TOTAL RECORDS INGESTED</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-indigo)' }}>{totalRecordsProcessed.toLocaleString()}</div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>AVG EXECUTION DURATION</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>{avgDuration}s</div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>DATABASE METRICS AUDIT</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-amber)' }}>PostgreSQL 16</div>
        </div>
      </div>

      {/* Filter & Controls Card */}
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
          <div className="card-title" style={{ margin: 0 }}>
            <History className="text-cyan-500" size={20} />
            <span>Execution Audit Trail</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', flexWrap: 'wrap' }}>
            <input
              type="text"
              className="form-input"
              placeholder="Search dataset or ID..."
              value={searchTerm}
              onChange={e => setSearchTerm(e.target.value)}
              style={{ width: '220px' }}
            />

            <select
              className="form-select"
              value={selectedStrategy}
              onChange={e => setSelectedStrategy(e.target.value)}
            >
              <option value="ALL">All Strategies / Events</option>
              <option value="DATASET_GENERATOR">Dataset Generator</option>
              <option value="DATASET_DEDUPLICATOR">Dataset Deduplicator</option>
              <option value={StrategyEnum.STRATEGY_1_PG_COPY}>Strategy 1 (pg_copy)</option>
              <option value={StrategyEnum.STRATEGY_2_VIRTUAL_THREADS}>Strategy 2 (Virtual Threads)</option>
              <option value={StrategyEnum.STRATEGY_3_REDPANDA}>Strategy 3 (Redpanda)</option>
              <option value={StrategyEnum.STRATEGY_4_UNIX_SHELL}>Strategy 4 (Unix Shell)</option>
              <option value={StrategyEnum.STRATEGY_5_DUCKDB}>Strategy 5 (DuckDB)</option>
            </select>

            <button onClick={fetchHistory} className="btn btn-outline" disabled={isLoading}>
              <RefreshCw size={16} className={isLoading ? 'animate-spin' : ''} /> Refresh
            </button>
          </div>
        </div>

        {/* History Table */}
        <div className="table-container" style={{ marginTop: '1.5rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Job ID</th>
                <th>Strategy</th>
                <th>Dataset File</th>
                <th>Total Records</th>
                <th>Success</th>
                <th>Failed</th>
                <th>Duration</th>
                <th>Status</th>
                <th>Executed At</th>
              </tr>
            </thead>
            <tbody>
              {paginatedList.length === 0 ? (
                <tr>
                  <td colSpan={9} style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-muted)' }}>
                    No execution history entries found.
                  </td>
                </tr>
              ) : (
                paginatedList.map(item => (
                  <tr key={item.id}>
                    <td style={{ fontFamily: 'monospace', fontWeight: 600 }}>{item.id.substring(0, 8)}...</td>
                    <td style={{ fontWeight: 600 }}>{item.strategyName}</td>
                    <td>{item.fileName}</td>
                    <td>{(item.totalRecords || 0).toLocaleString()}</td>
                    <td style={{ color: 'var(--accent-emerald)', fontWeight: 600 }}>{(item.successCount || 0).toLocaleString()}</td>
                    <td style={{ color: item.failedCount > 0 ? 'var(--accent-rose)' : 'inherit' }}>{item.failedCount || 0}</td>
                    <td style={{ fontWeight: 600, color: 'var(--accent-cyan)' }}>
                      {((item.durationMs || 0) / 1000).toFixed(2)}s
                    </td>
                    <td>
                      <span className={`badge badge-${(item.status || 'COMPLETED').toLowerCase()}`}>
                        {item.status || 'COMPLETED'}
                      </span>
                    </td>
                    <td style={{ color: 'var(--text-muted)' }}>
                      {item.executedAt ? new Date(item.executedAt).toLocaleString() : 'Just now'}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination Controls */}
        {filteredList.length > 0 && (
          <div style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginTop: '1.5rem',
            paddingTop: '1rem',
            borderTop: '1px solid var(--border-color)',
            flexWrap: 'wrap',
            gap: '1rem'
          }}>
            <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
              Showing <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{Math.min(filteredList.length, (currentPage - 1) * itemsPerPage + 1)}</span> to{' '}
              <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{Math.min(filteredList.length, currentPage * itemsPerPage)}</span> of{' '}
              <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{filteredList.length}</span> entries
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <button
                className="btn btn-outline"
                style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}
                disabled={currentPage === 1}
                onClick={() => setCurrentPage(prev => Math.max(1, prev - 1))}
              >
                Previous
              </button>

              <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', padding: '0 0.5rem' }}>
                Page <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{currentPage}</span> of{' '}
                <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{totalPages || 1}</span>
              </span>

              <button
                className="btn btn-outline"
                style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}
                disabled={currentPage === totalPages || totalPages === 0}
                onClick={() => setCurrentPage(prev => Math.min(totalPages, prev + 1))}
              >
                Next
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
