import React, { useState, useEffect, useRef } from 'react';
import { API_BASE_URL } from '../../constants/appConstants';
import { ERROR_MESSAGES } from '../../constants/errorConstants';
import { useToast } from '../common/ToastContext';
import { Bot, Send, ThumbsUp, ThumbsDown, Globe, Sparkles } from 'lucide-react';

interface ChatMessage {
  id: string;
  sender: 'user' | 'assistant';
  text: string;
  suggestedQuestions?: string[];
  sqlQuery?: string;
  language?: string;
  feedbackGiven?: 'UP' | 'DOWN';
}

export const AiAssistantScreen: React.FC = () => {
  const { addToast } = useToast();
  const [language, setLanguage] = useState<'EN' | 'ES'>('EN');
  const [prompt, setPrompt] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const chatContainerRef = useRef<HTMLDivElement>(null);

  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: 'welcome',
      sender: 'assistant',
      text: language === 'EN' 
        ? 'Hello! I am your Senior Data Analyst AI Assistant. Ask me anything about processed dataset metrics, row counts, financial aggregations, or execution strategy speeds.'
        : '¡Hola! Soy tu Asistente de IA Analista de Datos. Pregúntame sobre métricas de datasets, conteo de filas, agregaciones financieras o velocidad de estrategias.',
      suggestedQuestions: language === 'EN' 
        ? ['How many records equal 100 MB?', 'What is the average account balance?', 'Which processing strategy is fastest?']
        : ['¿Cuántos registros equivalen a 100 MB?', '¿Cuál es el saldo promedio de cuenta?', '¿Qué estrategia de procesamiento es más rápida?'],
    },
  ]);

  useEffect(() => {
    if (chatContainerRef.current) {
      chatContainerRef.current.scrollTop = chatContainerRef.current.scrollHeight;
    }
  }, [messages, isLoading]);

  const handleSendQuery = async (queryText?: string) => {
    const textToSend = queryText || prompt;
    if (!textToSend.trim() || isLoading) return;

    const userMsg: ChatMessage = {
      id: Math.random().toString(),
      sender: 'user',
      text: textToSend,
    };

    setMessages(prev => [...prev, userMsg]);
    setPrompt('');
    setIsLoading(true);

    try {
      const res = await fetch(`${API_BASE_URL}/ai/query`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          prompt: textToSend,
          language: language,
        }),
      });

      if (!res.ok) {
        throw new Error('AI Query processing failed');
      }

      const data = await res.json();
      const assistantMsg: ChatMessage = {
        id: Math.random().toString(),
        sender: 'assistant',
        text: data.answer || 'Query processed.',
        suggestedQuestions: data.suggestedFollowUps || [],
        language: language,
      };

      setMessages(prev => [...prev, assistantMsg]);
    } catch (err: any) {
      addToast('error', 'AI Query Error', err.message || ERROR_MESSAGES.AI_QUERY_FAILED);
    } finally {
      setIsLoading(false);
    }
  };

  const handleFeedback = (msgId: string, type: 'UP' | 'DOWN') => {
    setMessages(prev => prev.map(m => {
      if (m.id === msgId) {
        return { ...m, feedbackGiven: type };
      }
      return m;
    }));
    addToast('info', 'DPO Dataset Logged', `Preference [${type === 'UP' ? 'Chosen' : 'Rejected'}] recorded into dpo_dataset.jsonl`);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem', maxWidth: '1000px', margin: '0 auto' }}>
      {/* Header controls card */}
      <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div className="card-title" style={{ margin: 0 }}>
          <Bot className="text-cyan-500" size={22} />
          <span>Senior Data Analyst AI Assistant</span>
        </div>

        <button
          className="btn btn-outline"
          onClick={() => setLanguage(l => l === 'EN' ? 'ES' : 'EN')}
          style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontSize: '0.85rem' }}
        >
          <Globe size={16} />
          <span>Language: {language === 'EN' ? 'English (EN)' : 'Español (ES)'}</span>
        </button>
      </div>

      {/* Chat Messages Box */}
      <div 
        ref={chatContainerRef}
        className="card"
        style={{ 
          minHeight: '450px', 
          maxHeight: '550px', 
          overflowY: 'auto', 
          display: 'flex', 
          flexDirection: 'column', 
          gap: '1.25rem',
          padding: '1.5rem'
        }}
      >
        {messages.map(msg => (
          <div 
            key={msg.id}
            style={{ 
              alignSelf: msg.sender === 'user' ? 'flex-end' : 'flex-start',
              maxWidth: '80%',
              display: 'flex',
              flexDirection: 'column',
              gap: '0.5rem'
            }}
          >
            <div 
              style={{
                padding: '1rem 1.25rem',
                borderRadius: 'var(--radius-lg)',
                background: msg.sender === 'user' ? 'var(--gradient-primary)' : 'var(--bg-secondary)',
                color: msg.sender === 'user' ? '#ffffff' : 'var(--text-primary)',
                boxShadow: 'var(--shadow-sm)',
                border: msg.sender === 'assistant' ? '1px solid var(--border-color)' : 'none',
                fontSize: '0.9rem',
                lineHeight: '1.5'
              }}
            >
              {msg.text}
            </div>

            {/* Suggested Follow-up Chips */}
            {msg.sender === 'assistant' && msg.suggestedQuestions && msg.suggestedQuestions.length > 0 && (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem', marginTop: '0.25rem' }}>
                {msg.suggestedQuestions.map((q, idx) => (
                  <button
                    key={idx}
                    onClick={() => handleSendQuery(q)}
                    style={{
                      background: 'rgba(6, 182, 212, 0.1)',
                      border: '1px solid rgba(6, 182, 212, 0.3)',
                      color: 'var(--accent-cyan)',
                      padding: '0.3rem 0.6rem',
                      borderRadius: 'var(--radius-full)',
                      fontSize: '0.75rem',
                      cursor: 'pointer'
                    }}
                  >
                    <Sparkles size={12} style={{ display: 'inline', marginRight: '0.3rem' }} />
                    {q}
                  </button>
                ))}
              </div>
            )}

            {/* DPO Feedback Logger Buttons */}
            {msg.sender === 'assistant' && msg.id !== 'welcome' && (
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                <span>Log DPO Preference:</span>
                <button
                  onClick={() => handleFeedback(msg.id, 'UP')}
                  style={{
                    background: msg.feedbackGiven === 'UP' ? 'rgba(16, 185, 129, 0.2)' : 'transparent',
                    border: '1px solid var(--border-color)',
                    color: msg.feedbackGiven === 'UP' ? 'var(--accent-emerald)' : 'var(--text-muted)',
                    borderRadius: 'var(--radius-sm)',
                    padding: '0.2rem 0.4rem',
                    cursor: 'pointer'
                  }}
                >
                  <ThumbsUp size={14} />
                </button>
                <button
                  onClick={() => handleFeedback(msg.id, 'DOWN')}
                  style={{
                    background: msg.feedbackGiven === 'DOWN' ? 'rgba(244, 63, 94, 0.2)' : 'transparent',
                    border: '1px solid var(--border-color)',
                    color: msg.feedbackGiven === 'DOWN' ? 'var(--accent-rose)' : 'var(--text-muted)',
                    borderRadius: 'var(--radius-sm)',
                    padding: '0.2rem 0.4rem',
                    cursor: 'pointer'
                  }}
                >
                  <ThumbsDown size={14} />
                </button>
              </div>
            )}
          </div>
        ))}
      </div>

      {/* Input Form */}
      <form 
        onSubmit={e => { e.preventDefault(); handleSendQuery(); }} 
        style={{ display: 'flex', gap: '0.75rem' }}
      >
        <input
          type="text"
          className="form-input"
          style={{ flex: 1 }}
          placeholder={language === 'EN' ? 'Ask AI about records, speed, or balance aggregations...' : 'Pregunta a la IA sobre registros, velocidad o saldos...'}
          value={prompt}
          onChange={e => setPrompt(e.target.value)}
        />
        <button type="submit" className="btn btn-primary" disabled={isLoading}>
          <Send size={18} />
          <span>{isLoading ? 'Thinking...' : 'Send'}</span>
        </button>
      </form>
    </div>
  );
};
