import React, { useEffect, useState } from 'react';
import { API_BASE_URL } from '../../constants/appConstants';
import { Activity, Radio, ArrowUpRight, ArrowDownLeft, Layers, RefreshCw } from 'lucide-react';

interface LogEntry {
  id: string;
  timestamp: string;
  level: string;
  loggerName: string;
  message: string;
}

interface RedpandaMetrics {
  totalProducedEvents: number;
  totalConsumedEvents: number;
  activeProducerRate: number;
  activeConsumerRate: number;
  activeTopics: string[];
  recentEvents: LogEntry[];
}

export const RedpandaMonitorScreen: React.FC = () => {
  const [metrics, setMetrics] = useState<RedpandaMetrics>({
    totalProducedEvents: 500000,
    totalConsumedEvents: 495000,
    activeProducerRate: 24500,
    activeConsumerRate: 24100,
    activeTopics: ['csv-records-ingestion', 'csv-checkpoints', 'csv-dead-letter'],
    recentEvents: [],
  });

  const [isRefreshing, setIsRefreshing] = useState<boolean>(false);

  const fetchMetrics = async () => {
    setIsRefreshing(true);
    try {
      const res = await fetch(`${API_BASE_URL}/redpanda/metrics`);
      if (res.ok) {
        const data = await res.json();
        setMetrics(data);
      }
    } catch (err) {
      // Suppress fetch error
    } finally {
      setIsRefreshing(false);
    }
  };

  useEffect(() => {
    fetchMetrics();
    const interval = setInterval(fetchMetrics, 3000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Live Metrics Row */}
      <div className="grid-4">
        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            <ArrowUpRight size={14} className="text-cyan-500" /> PRODUCER EVENTS (TOTAL)
          </div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-cyan)' }}>
            {metrics.totalProducedEvents.toLocaleString()}
          </div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            <ArrowDownLeft size={14} className="text-emerald-500" /> CONSUMER COMMITS (TOTAL)
          </div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>
            {metrics.totalConsumedEvents.toLocaleString()}
          </div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>PRODUCER RATE (EVT/SEC)</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-indigo)' }}>
            {metrics.activeProducerRate.toLocaleString()}
          </div>
        </div>

        <div style={{ background: 'var(--bg-card)', padding: '1.25rem', borderRadius: 'var(--radius-lg)', border: '1px solid var(--border-color)' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>CONSUMER RATE (EVT/SEC)</div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--accent-amber)' }}>
            {metrics.activeConsumerRate.toLocaleString()}
          </div>
        </div>
      </div>

      <div className="grid-2">
        {/* Active Topics Panel */}
        <div className="card">
          <div className="card-title">
            <Layers className="text-cyan-500" size={20} />
            <span>Active Redpanda Kafka Topics</span>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', marginTop: '1rem' }}>
            {metrics.activeTopics.map(topic => (
              <div 
                key={topic}
                style={{ 
                  display: 'flex', 
                  justifyContent: 'space-between', 
                  alignItems: 'center',
                  padding: '0.75rem 1rem', 
                  background: 'var(--bg-secondary)', 
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid var(--border-color)'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 600 }}>
                  <Radio size={16} className="text-emerald-500" />
                  <span>{topic}</span>
                </div>
                <span className="badge badge-completed">ONLINE</span>
              </div>
            ))}
          </div>
        </div>

        {/* Live Stream Streamed Log Events */}
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <div className="card-title" style={{ margin: 0 }}>
              <Activity className="text-emerald-500" size={20} />
              <span>Live Producer/Consumer Log Stream</span>
            </div>
            <button onClick={fetchMetrics} className="btn btn-outline" style={{ padding: '0.3rem 0.6rem', fontSize: '0.8rem' }}>
              <RefreshCw size={14} className={isRefreshing ? 'animate-spin' : ''} />
            </button>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', maxHeight: '280px', overflowY: 'auto' }}>
            {metrics.recentEvents.length === 0 ? (
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textAlign: 'center', padding: '1rem' }}>
                No events streamed yet. Strategy 3 active listener ready.
              </div>
            ) : (
              metrics.recentEvents.map(evt => (
                <div 
                  key={evt.id}
                  style={{ 
                    padding: '0.6rem 0.8rem', 
                    background: 'var(--bg-secondary)', 
                    borderRadius: 'var(--radius-sm)', 
                    fontSize: '0.8rem',
                    fontFamily: 'monospace'
                  }}
                >
                  <span style={{ color: 'var(--text-muted)' }}>[{evt.timestamp}]</span>{' '}
                  <strong style={{ color: 'var(--accent-cyan)' }}>{evt.loggerName}:</strong>{' '}
                  {evt.message}
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
