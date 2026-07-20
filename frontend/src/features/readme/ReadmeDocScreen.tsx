import React, { useState } from 'react';
import { BookOpen, Globe, Layers, Zap } from 'lucide-react';

export const ReadmeDocScreen: React.FC = () => {
  const [lang, setLang] = useState<'EN' | 'ES'>('EN');

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem', maxWidth: '1100px', margin: '0 auto' }}>
      {/* Header controls */}
      <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div className="card-title" style={{ margin: 0 }}>
          <BookOpen className="text-cyan-500" size={22} />
          <span>Interactive Documentation & System Architecture</span>
        </div>

        <button 
          className="btn btn-outline"
          onClick={() => setLang(l => l === 'EN' ? 'ES' : 'EN')}
        >
          <Globe size={16} />
          <span>Language: {lang === 'EN' ? 'English (EN)' : 'Español (ES)'}</span>
        </button>
      </div>

      {/* Architecture Flow Visualizer */}
      <div className="card" style={{ borderTop: '4px solid var(--accent-cyan)' }}>
        <div className="card-title">
          <Zap className="text-cyan-500" size={20} />
          <span>{lang === 'EN' ? 'Multithreaded System Architecture Diagram' : 'Diagrama de Arquitectura Multihilo'}</span>
        </div>

        <div 
          style={{ 
            marginTop: '1rem', 
            padding: '1.5rem', 
            background: 'var(--bg-secondary)', 
            borderRadius: 'var(--radius-lg)', 
            border: '1px solid var(--border-color)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1.5rem'
          }}
        >
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', textAlign: 'center' }}>
            <div style={{ padding: '1rem', background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', border: '1px solid var(--accent-cyan)' }}>
              <strong style={{ color: 'var(--accent-cyan)' }}>1. Parametric Dataset</strong>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '0.4rem' }}>CSV/TXT 1GB+ Generator</div>
            </div>

            <div style={{ padding: '1rem', background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', border: '1px solid var(--accent-indigo)' }}>
              <strong style={{ color: 'var(--accent-indigo)' }}>2. Strategy Orchestrator</strong>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '0.4rem' }}>5 Multithreaded Handlers</div>
            </div>

            <div style={{ padding: '1rem', background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', border: '1px solid var(--accent-emerald)' }}>
              <strong style={{ color: 'var(--accent-emerald)' }}>3. Storage & Analytics</strong>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '0.4rem' }}>PostgreSQL 16 & Redpanda</div>
            </div>
          </div>
        </div>
      </div>

      {/* Feature Comparison Matrix */}
      <div className="card">
        <div className="card-title">
          <Layers className="text-indigo-500" size={20} />
          <span>{lang === 'EN' ? '5 Strategy Matrix & Capability Table' : 'Matriz de 5 Estrategias y Capacidades'}</span>
        </div>

        <div className="table-container" style={{ marginTop: '1rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Strategy Name</th>
                <th>Category</th>
                <th>Throughput Focus</th>
                <th>Job Controls</th>
                <th>PostgreSQL Ingestion</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td style={{ fontWeight: 700 }}>Strategy 1: pg_copy</td>
                <td>Core JVM</td>
                <td style={{ color: 'var(--accent-cyan)', fontWeight: 600 }}>Memory-Mapped STDIN</td>
                <td><span className="badge badge-completed">SUPPORTED</span></td>
                <td>Direct STDIN Copy</td>
              </tr>
              <tr>
                <td style={{ fontWeight: 700 }}>Strategy 2: Virtual Threads</td>
                <td>Core JVM</td>
                <td style={{ color: 'var(--accent-indigo)', fontWeight: 600 }}>Project Loom JDBC Batch</td>
                <td><span className="badge badge-completed">SUPPORTED</span></td>
                <td>Spring JDBC Batch</td>
              </tr>
              <tr>
                <td style={{ fontWeight: 700 }}>Strategy 3: Redpanda Kafka</td>
                <td>Core JVM</td>
                <td style={{ color: 'var(--accent-emerald)', fontWeight: 600 }}>Event Producer-Consumer</td>
                <td><span className="badge badge-completed">SUPPORTED</span></td>
                <td>Worker Ingestion</td>
              </tr>
              <tr>
                <td style={{ fontWeight: 700 }}>Strategy 4: Unix Shell Script</td>
                <td>Alternative</td>
                <td style={{ color: 'var(--accent-amber)', fontWeight: 600 }}>awk + GNU parallel + psql</td>
                <td><span className="badge badge-pending">OS LIMIT</span></td>
                <td>Native Client psql</td>
              </tr>
              <tr>
                <td style={{ fontWeight: 700 }}>Strategy 5: DuckDB Vectorized</td>
                <td>Alternative</td>
                <td style={{ color: 'var(--accent-purple)', fontWeight: 600 }}>C++ Vectorized SIMD</td>
                <td><span className="badge badge-pending">ENGINE EXECUTOR</span></td>
                <td>DuckDB Engine</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
