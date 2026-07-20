import React from 'react';
import { useTheme } from './ThemeContext';
import { Sun, Moon, Server } from 'lucide-react';
import { ScreenView } from './Sidebar';

interface HeaderProps {
  currentView: ScreenView;
}

export const Header: React.FC<HeaderProps> = ({ currentView }) => {
  const { theme, toggleTheme } = useTheme();

  const getTitle = () => {
    switch (currentView) {
      case 'orchestrator': return 'Core Strategy Orchestration Engine';
      case 'alternative': return 'Alternative Techniques Engine (Unix Shell & DuckDB)';
      case 'history': return 'Execution History Dashboard';
      case 'redpanda': return 'Redpanda Event Producer & Consumer Stream Monitor';
      case 'logs': return 'Real-Time Log Viewer';
      case 'generator': return 'Parametric Generator & ID DESC Deduplicator';
      case 'aiassistant': return 'Bilingual AI Assistant & DPO Dataset Logger';
      case 'explorer': return 'Database Explorer (csv_records)';
      case 'readme': return 'System Documentation & Mermaid Diagrams';
    }
  };

  return (
    <header className="header">
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
        <h2 style={{ fontSize: '1.1rem', fontWeight: 600 }}>{getTitle()}</h2>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontSize: '0.8rem', color: 'var(--text-muted)' }}>
          <Server size={14} className="text-emerald-500" />
          <span>PostgreSQL 16 & Redpanda Online</span>
        </div>

        <button
          onClick={toggleTheme}
          className="btn btn-outline"
          style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }}
          title="Toggle Dark/Light Mode"
        >
          {theme === 'dark' ? <Sun size={16} /> : <Moon size={16} />}
          <span>{theme === 'dark' ? 'Light Mode' : 'Dark Mode'}</span>
        </button>
      </div>
    </header>
  );
};
