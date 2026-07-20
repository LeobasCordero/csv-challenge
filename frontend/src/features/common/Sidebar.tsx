import React from 'react';
import { 
  Zap, 
  Terminal, 
  History, 
  Activity, 
  FileText, 
  Cpu, 
  Bot, 
  Database, 
  BookOpen 
} from 'lucide-react';

export type ScreenView = 
  | 'orchestrator'
  | 'alternative'
  | 'history'
  | 'redpanda'
  | 'logs'
  | 'generator'
  | 'aiassistant'
  | 'explorer'
  | 'readme';

interface SidebarProps {
  currentView: ScreenView;
  onSelectView: (view: ScreenView) => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ currentView, onSelectView }) => {
  const menuItems: { view: ScreenView; label: string; icon: React.ReactNode }[] = [
    { view: 'orchestrator', label: 'Core Orchestrator', icon: <Zap size={18} /> },
    { view: 'alternative', label: 'Alternative Strategies', icon: <Terminal size={18} /> },
    { view: 'history', label: 'Execution History', icon: <History size={18} /> },
    { view: 'redpanda', label: 'Redpanda Stream Monitor', icon: <Activity size={18} /> },
    { view: 'logs', label: 'Real-Time Log Stream', icon: <FileText size={18} /> },
    { view: 'generator', label: 'Dataset Generator', icon: <Cpu size={18} /> },
    { view: 'aiassistant', label: 'AI Assistant & DPO', icon: <Bot size={18} /> },
    { view: 'explorer', label: 'Database Explorer', icon: <Database size={18} /> },
    { view: 'readme', label: 'Docs & Architecture', icon: <BookOpen size={18} /> },
  ];

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <Zap className="text-cyan-500" size={24} />
        <div>
          <div className="sidebar-title">CSV Engine</div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Java 21 Benchmark</div>
        </div>
      </div>
      <ul className="nav-menu">
        {menuItems.map(item => (
          <li
            key={item.view}
            className={`nav-item ${currentView === item.view ? 'active' : ''}`}
            onClick={() => onSelectView(item.view)}
          >
            {item.icon}
            <span>{item.label}</span>
          </li>
        ))}
      </ul>
    </aside>
  );
};
