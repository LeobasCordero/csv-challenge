import React, { useState, useEffect } from 'react';
import { API_BASE_URL, DEFAULT_FILE_SIZE_MB, DEFAULT_INVALID_RECORD_PERCENTAGE } from '../../constants/appConstants';
import { ERROR_MESSAGES } from '../../constants/errorConstants';
import { FileFormatEnum } from '../../enums/strategyEnum';
import { useToast } from '../common/ToastContext';
import { Cpu, FileSpreadsheet, Play, CheckCircle, RefreshCw, Trash2 } from 'lucide-react';

export const GeneratorDeduplicatorScreen: React.FC = () => {
  const { addToast } = useToast();

  // Generator state
  const [sizeMb, setSizeMb] = useState<number>(DEFAULT_FILE_SIZE_MB);
  const [invalidPercentage, setInvalidPercentage] = useState<number>(DEFAULT_INVALID_RECORD_PERCENTAGE);
  const [fileFormat, setFileFormat] = useState<FileFormatEnum>(FileFormatEnum.CSV);
  const [filePrefix, setFilePrefix] = useState<string>('dataset');
  const [isGenerating, setIsGenerating] = useState<boolean>(false);
  const [generatedFileResult, setGeneratedFileResult] = useState<string | null>(null);

  // Deduplicator state
  const [dedupTargetFile, setDedupTargetFile] = useState<string>('');
  const [availableFiles, setAvailableFiles] = useState<string[]>([]);
  const [isDeduplicating, setIsDeduplicating] = useState<boolean>(false);
  const [dedupResultFile, setDedupResultFile] = useState<string | null>(null);

  // Storage cleanup state
  const [isCleaning, setIsCleaning] = useState<boolean>(false);

  const loadAvailableFiles = async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/generator/files`);
      if (res.ok) {
        const files: string[] = await res.json();
        setAvailableFiles(files);
        if (files.length > 0 && !dedupTargetFile) {
          setDedupTargetFile(files[0]);
        }
      }
    } catch (err) {
      // Ignore initial load errors
    }
  };

  useEffect(() => {
    loadAvailableFiles();
  }, []);

  const handleCleanStorage = async () => {
    if (!window.confirm('¿Está seguro de eliminar todos los archivos CSV/TXT generados en el almacenamiento?')) {
      return;
    }
    setIsCleaning(true);
    try {
      const res = await fetch(`${API_BASE_URL}/generator/files`, {
        method: 'DELETE',
      });
      if (!res.ok) {
        throw new Error('Failed to clean storage files');
      }
      const data = await res.json();
      addToast('success', 'Almacenamiento Limpiado', data.message || `Se eliminaron ${data.deletedCount} archivos.`);
      setAvailableFiles([]);
      setDedupTargetFile('');
      setGeneratedFileResult(null);
      setDedupResultFile(null);
      loadAvailableFiles();
    } catch (err: any) {
      addToast('error', 'Error al Limpiar', err.message || 'No se pudieron eliminar los archivos');
    } finally {
      setIsCleaning(false);
    }
  };

  const handleGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsGenerating(true);
    try {
      const res = await fetch(`${API_BASE_URL}/generator/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          targetSizeMb: sizeMb,
          invalidRecordPercentage: invalidPercentage,
          fileFormat: fileFormat,
          filePrefix: filePrefix,
        }),
      });

      if (!res.ok) {
        throw new Error('Dataset generation request failed');
      }

      const data = await res.json();
      const dateStr = new Date().toISOString().replace(/[-:T]/g, '').slice(0, 13);
      const generatedName = `${filePrefix}_${sizeMb}MB_COMPLETED_${dateStr}.${fileFormat.toLowerCase()}`;
      setGeneratedFileResult(generatedName);
      setDedupTargetFile(generatedName);
      addToast('success', 'Generator Task Started', `Job ID ${data.jobId} created.`);
      
      // Refresh available files after brief delay
      setTimeout(loadAvailableFiles, 1500);
    } catch (err: any) {
      addToast('error', 'Generation Error', err.message || ERROR_MESSAGES.GENERATOR_FAILED);
    } finally {
      setIsGenerating(false);
    }
  };

  const handleDeduplicate = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsDeduplicating(true);
    try {
      const res = await fetch(`${API_BASE_URL}/deduplication/clean`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          targetFileName: dedupTargetFile,
          exportFormat: fileFormat,
        }),
      });

      if (!res.ok) {
        throw new Error('Deduplication job request failed');
      }

      const data = await res.json();
      const cleanedName = dedupTargetFile.replace('_COMPLETED_', '_DEDUPLICATED_ID_DESC_');
      setDedupResultFile(cleanedName);
      addToast('success', 'Deduplication Completed', `Cleaned dataset exported for job ${data.jobId}`);
      setTimeout(loadAvailableFiles, 1500);
    } catch (err: any) {
      addToast('error', 'Deduplication Error', err.message || ERROR_MESSAGES.DEDUPLICATION_FAILED);
    } finally {
      setIsDeduplicating(false);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.25rem', fontWeight: 700, margin: 0 }}>Generación &amp; Limpieza de Archivos</h2>
          <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Administre y purgue datasets sintéticos (.csv / .txt) en almacenamiento temporal</span>
        </div>
        <button 
          onClick={handleCleanStorage} 
          className="btn btn-rose" 
          disabled={isCleaning}
          style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
        >
          <Trash2 size={16} />
          <span>{isCleaning ? 'Limpiando...' : 'Limpiar Archivos CSV/TXT'}</span>
        </button>
      </div>

      <div className="grid-2">
        {/* Parametric Generator Card */}
        <div className="card" style={{ borderTop: '4px solid var(--accent-cyan)' }}>
          <div className="card-title">
            <Cpu className="text-cyan-500" size={22} />
            <span>Parametric Dataset Generator</span>
          </div>
          <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginTop: '0.4rem' }}>
            Generates synthetic multi-gigabyte datasets with parameterized invalid data percentages (0-50%) for stress testing.
          </p>

          <form onSubmit={handleGenerate} style={{ marginTop: '1.25rem' }}>
            <div className="form-group">
              <label className="form-label">Target File Size (MB)</label>
              <input
                type="number"
                className="form-input"
                value={sizeMb}
                onChange={e => setSizeMb(Number(e.target.value))}
                min={1}
                max={10000}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Invalid Data Ratio (0 - 50%)</label>
              <input
                type="number"
                className="form-input"
                value={invalidPercentage}
                onChange={e => setInvalidPercentage(Number(e.target.value))}
                min={0}
                max={50}
                required
              />
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
              <div className="form-group">
                <label className="form-label">Format</label>
                <select className="form-select" value={fileFormat} onChange={e => setFileFormat(e.target.value as FileFormatEnum)}>
                  <option value={FileFormatEnum.CSV}>CSV (.csv)</option>
                  <option value={FileFormatEnum.TXT}>TXT (.txt)</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">File Prefix</label>
                <input
                  type="text"
                  className="form-input"
                  value={filePrefix}
                  onChange={e => setFilePrefix(e.target.value)}
                  required
                />
              </div>
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={isGenerating}>
              <Play size={18} />
              <span>{isGenerating ? 'Generating Dataset...' : 'Trigger Generator Job'}</span>
            </button>
          </form>

          {generatedFileResult && (
            <div style={{ marginTop: '1.25rem', padding: '0.85rem', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)', fontSize: '0.85rem' }}>
              <div style={{ color: 'var(--accent-emerald)', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                <CheckCircle size={16} /> Dataset File Generated
              </div>
              <div style={{ fontFamily: 'monospace', marginTop: '0.3rem', color: 'var(--text-primary)' }}>
                {generatedFileResult}
              </div>
            </div>
          )}
        </div>

        {/* Deduplication & Export Card (ID DESC) */}
        <div className="card" style={{ borderTop: '4px solid var(--accent-indigo)' }}>
          <div className="card-title">
            <FileSpreadsheet className="text-indigo-500" size={22} />
            <span>Standalone Deduplicator & Exporter</span>
          </div>
          <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginTop: '0.4rem' }}>
            Deduplicates records using ConcurrentHashMap/Caffeine hash indexing, removes corrupted entries, and exports dataset sorted by <strong>ID DESCENDING</strong>.
          </p>

          <form onSubmit={handleDeduplicate} style={{ marginTop: '1.25rem' }}>
            <div className="form-group">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.4rem' }}>
                <label className="form-label" style={{ marginBottom: 0 }}>Target Dataset File to Clean</label>
                <button
                  type="button"
                  onClick={loadAvailableFiles}
                  style={{ background: 'none', border: 'none', color: 'var(--accent-indigo)', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', fontSize: '0.8rem' }}
                >
                  <RefreshCw size={14} /> Refresh List
                </button>
              </div>

              {availableFiles.length > 0 ? (
                <select
                  className="form-select"
                  value={dedupTargetFile}
                  onChange={e => setDedupTargetFile(e.target.value)}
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
                  value={dedupTargetFile}
                  onChange={e => setDedupTargetFile(e.target.value)}
                  placeholder="e.g. dataset_10MB_COMPLETED_20260720_1515.csv"
                  required
                />
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Export Format</label>
              <select className="form-select" value={fileFormat} onChange={e => setFileFormat(e.target.value as FileFormatEnum)}>
                <option value={FileFormatEnum.CSV}>CSV (.csv)</option>
                <option value={FileFormatEnum.TXT}>TXT (.txt)</option>
              </select>
            </div>

            <button type="submit" className="btn btn-emerald" style={{ width: '100%', marginTop: '1rem' }} disabled={isDeduplicating || !dedupTargetFile}>
              <Play size={18} />
              <span>{isDeduplicating ? 'Deduplicating & Sorting...' : 'Run Deduplicator (ID DESC)'}</span>
            </button>
          </form>

          {dedupResultFile && (
            <div style={{ marginTop: '1.25rem', padding: '0.85rem', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)', fontSize: '0.85rem' }}>
              <div style={{ color: 'var(--accent-indigo)', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                <CheckCircle size={16} /> Cleaned File Exported (ID DESC)
              </div>
              <div style={{ fontFamily: 'monospace', marginTop: '0.3rem', color: 'var(--text-primary)' }}>
                {dedupResultFile}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
