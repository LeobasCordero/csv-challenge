import React, { useState } from 'react';
import { ThemeProvider } from './features/common/ThemeContext';
import { ToastProvider } from './features/common/ToastContext';
import { ToastContainer } from './features/common/ToastContainer';
import { Sidebar, ScreenView } from './features/common/Sidebar';
import { Header } from './features/common/Header';

import { OrchestratorScreen } from './features/orchestrator/OrchestratorScreen';
import { AlternativeTechniquesScreen } from './features/alternative/AlternativeTechniquesScreen';
import { ExecutionHistoryScreen } from './features/history/ExecutionHistoryScreen';
import { RedpandaMonitorScreen } from './features/redpanda/RedpandaMonitorScreen';
import { LogsViewerScreen } from './features/logs/LogsViewerScreen';
import { GeneratorDeduplicatorScreen } from './features/generator/GeneratorDeduplicatorScreen';
import { AiAssistantScreen } from './features/aiassistant/AiAssistantScreen';
import { DatabaseExplorerScreen } from './features/explorer/DatabaseExplorerScreen';
import { ReadmeDocScreen } from './features/readme/ReadmeDocScreen';

export const App: React.FC = () => {
  const [currentView, setCurrentView] = useState<ScreenView>('orchestrator');

  const renderScreen = () => {
    switch (currentView) {
      case 'orchestrator': return <OrchestratorScreen />;
      case 'alternative': return <AlternativeTechniquesScreen />;
      case 'history': return <ExecutionHistoryScreen />;
      case 'redpanda': return <RedpandaMonitorScreen />;
      case 'logs': return <LogsViewerScreen />;
      case 'generator': return <GeneratorDeduplicatorScreen />;
      case 'aiassistant': return <AiAssistantScreen />;
      case 'explorer': return <DatabaseExplorerScreen />;
      case 'readme': return <ReadmeDocScreen />;
    }
  };

  return (
    <ThemeProvider>
      <ToastProvider>
        <div className="app-container">
          <Sidebar currentView={currentView} onSelectView={setCurrentView} />
          <div className="main-content">
            <Header currentView={currentView} />
            <main className="page-content">
              {renderScreen()}
            </main>
          </div>
        </div>
        <ToastContainer />
      </ToastProvider>
    </ThemeProvider>
  );
};
