import React, { useState } from 'react';
import { BookOpen, Globe, Layers, Zap, Cpu, Server, Database, Terminal, BarChart2 } from 'lucide-react';

export const ReadmeDocScreen: React.FC = () => {
  const [lang, setLang] = useState<'EN' | 'ES'>('EN');

  const strategies = [
    {
      id: 'S1',
      title: lang === 'EN' ? 'Strategy 1: Concurrent Memory-Mapped pg_copy' : 'Estrategia 1: pg_copy Concurrente Mapeado en Memoria',
      category: 'Core JVM',
      icon: Database,
      color: 'var(--accent-cyan)',
      description: lang === 'EN' 
        ? 'Streams CSV binary chunks into PostgreSQL using native CopyManager STDIN protocol over Java NIO channels, bypassing SQL parsing.'
        : 'Transfiere flujos binarios CSV hacia PostgreSQL mediante el protocolo nativo CopyManager STDIN sobre canales NIO Java, omitiendo el análisis SQL.',
      highlights: lang === 'EN' 
        ? ['Direct STDIN Binary Channel', 'NIO Memory-Mapped Slicing', 'Highest Row Throughput']
        : ['Canal Binario Directo STDIN', 'Fragmentación Mapeada en Memoria NIO', 'Máximo Rendimiento por Fila']
    },
    {
      id: 'S2',
      title: lang === 'EN' ? 'Strategy 2: Virtual Threads Parallel Batching' : 'Estrategia 2: Paralelismo con Hilos Virtuales (Loom)',
      category: 'Core JVM',
      icon: Cpu,
      color: 'var(--accent-indigo)',
      description: lang === 'EN'
        ? 'Uses Java 21 Project Loom virtual threads (Executors.newVirtualThreadPerTaskExecutor) to concurrently insert batch SQL blocks via Spring JDBC.'
        : 'Utiliza hilos virtuales livianos de Java 21 (Project Loom) para insertar bloques SQL en paralelo mediante Spring JDBC.',
      highlights: lang === 'EN'
        ? ['Lightweight Loom Threads', 'Spring JdbcTemplate Batching', 'Zero Context-Switch Overhead']
        : ['Hilos Livianos Project Loom', 'Inserción Lote con JdbcTemplate', 'Sin Sobrecarga de Cambio de Contexto']
    },
    {
      id: 'S3',
      title: lang === 'EN' ? 'Strategy 3: Event Streaming Producer-Consumer' : 'Estrategia 3: Streaming Productor-Consumidor (Redpanda)',
      category: 'Core JVM',
      icon: Server,
      color: 'var(--accent-emerald)',
      description: lang === 'EN'
        ? 'Event-driven streaming via Redpanda (Kafka-compatible). Producer publishes CSV records to topics; Consumer workers pull events asynchronously into PostgreSQL.'
        : 'Streaming guiado por eventos usando Redpanda (Kafka). El productor emite registros CSV a tópicos y trabajadores consumidores persisten en PostgreSQL.',
      highlights: lang === 'EN'
        ? ['Kafka-Compatible Redpanda Cluster', 'Real-Time Producer & Consumer Telemetry', 'Resilient Backpressure']
        : ['Cluster Redpanda Compatible con Kafka', 'Telemetría Productor/Consumidor en Vivo', 'Manejo Resiliente de Contrapresión']
    },
    {
      id: 'S4',
      title: lang === 'EN' ? 'Strategy 4: Unix Shell Parallel Pipeline' : 'Estrategia 4: Pipeline Paralelo Unix Shell (ProcessBuilder)',
      category: 'Alternative Technique',
      icon: Terminal,
      color: 'var(--accent-amber)',
      description: lang === 'EN'
        ? 'Executes native OS pipeline scripts (awk + GNU parallel + psql COPY) via ProcessBuilder for bare-metal speed.'
        : 'Ejecuta scripts Unix nativos (awk + GNU parallel + psql COPY) mediante ProcessBuilder con velocidad bare-metal.',
      highlights: lang === 'EN'
        ? ['Native psql Command Client', 'GNU Parallel Core Slicing', 'Zero JVM Heap Footprint']
        : ['Cliente Nativo psql', 'Fragmentación GNU Parallel', 'Cero Consumo de Heap JVM']
    },
    {
      id: 'S5',
      title: lang === 'EN' ? 'Strategy 5: DuckDB High-Speed Vectorized Engine' : 'Estrategia 5: Motor Vectorizado SIMD DuckDB',
      category: 'Alternative Technique',
      icon: BarChart2,
      color: 'var(--accent-purple)',
      description: lang === 'EN'
        ? 'Embedded C++ vectorized analytics engine querying raw CSV/TXT files directly in memory using SIMD instructions without database insertion.'
        : 'Motor analítico C++ vectorizado que consulta archivos CSV/TXT directamente en memoria mediante instrucciones SIMD sin inserción previa a BD.',
      highlights: lang === 'EN'
        ? ['C++ Vectorized SIMD Pipeline', 'Zero-Copy Direct CSV Analytics', 'Ultra-Fast Aggregation Queries']
        : ['Pipeline Vectorizado C++ SIMD', 'Analítica Directa CSV Cero Copias', 'Consultas de Agregación Ultra Rápidas']
    }
  ];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem', maxWidth: '1100px', margin: '0 auto' }}>
      {/* Header controls */}
      <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div className="card-title" style={{ margin: 0 }}>
          <BookOpen className="text-cyan-500" size={22} />
          <span>{lang === 'EN' ? 'Interactive Documentation & Architecture' : 'Documentación Interactiva y Arquitectura'}</span>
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
          <span>{lang === 'EN' ? 'Multithreaded System Architecture' : 'Arquitectura del Sistema Multihilo'}</span>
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

      {/* 5 Strategy Detailed Breakdown */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
        <h2 style={{ fontSize: '1.2rem', fontWeight: 600 }}>
          {lang === 'EN' ? 'Detailed Strategy Breakdown (How Each Strategy Works)' : 'Explicación Detallada de las 5 Estrategias'}
        </h2>

        {strategies.map((strat) => {
          const IconComp = strat.icon;
          return (
            <div key={strat.id} className="card" style={{ borderLeft: `4px solid ${strat.color}` }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <IconComp style={{ color: strat.color }} size={22} />
                  <h3 style={{ fontSize: '1.05rem', fontWeight: 700, margin: 0 }}>{strat.title}</h3>
                </div>
                <span className="badge badge-completed">{strat.category}</span>
              </div>

              <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', lineHeight: '1.5', margin: '0 0 1rem 0' }}>
                {strat.description}
              </p>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                {strat.highlights.map((h, i) => (
                  <span key={i} style={{ 
                    fontSize: '0.75rem', 
                    padding: '0.25rem 0.6rem', 
                    borderRadius: 'var(--radius-sm)', 
                    background: 'var(--bg-secondary)', 
                    border: '1px solid var(--border-color)',
                    fontWeight: 500
                  }}>
                    ✓ {h}
                  </span>
                ))}
              </div>
            </div>
          );
        })}
      </div>

      {/* Feature Comparison Matrix */}
      <div className="card">
        <div className="card-title">
          <Layers className="text-indigo-500" size={20} />
          <span>{lang === 'EN' ? '5 Strategy Capability Matrix' : 'Matriz de Capacidades de las 5 Estrategias'}</span>
        </div>

        <div className="table-container" style={{ marginTop: '1rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Strategy Name</th>
                <th>Category</th>
                <th>Throughput Mechanism</th>
                <th>Job Controls</th>
                <th>Target Backend</th>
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
