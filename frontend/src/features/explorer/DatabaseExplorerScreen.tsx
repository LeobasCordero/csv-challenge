import React, { useEffect, useState } from 'react';
import { API_BASE_URL } from '../../constants/appConstants';
import { ERROR_MESSAGES } from '../../constants/errorConstants';
import { useToast } from '../common/ToastContext';
import { Database, Search, ChevronLeft, ChevronRight, RefreshCw } from 'lucide-react';

interface RecordItem {
  id: number;
  username: string;
  firstName: string;
  fatherLastName: string;
  motherLastName: string;
  email: string;
  age: number;
  gender: string;
  phoneNumber: string;
  countryCode: string;
  city: string;
  taxId: string;
  accountBalance: number;
  status: string;
  createdAt: string;
}

export const DatabaseExplorerScreen: React.FC = () => {
  const { addToast } = useToast();
  const [records, setRecords] = useState<RecordItem[]>([]);
  const [page, setPage] = useState<number>(0);
  const [size] = useState<number>(20);
  const [search, setSearch] = useState<string>('');
  const [totalElements, setTotalElements] = useState<number>(0);
  const [totalPages, setTotalPages] = useState<number>(0);
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const fetchRecords = async () => {
    setIsLoading(true);
    try {
      const url = `${API_BASE_URL}/records?page=${page}&size=${size}&search=${encodeURIComponent(search)}`;
      const res = await fetch(url);
      if (!res.ok) {
        throw new Error('Failed to fetch database records');
      }

      const data = await res.json();
      setRecords(data.content || []);
      setTotalElements(data.totalElements || 0);
      setTotalPages(data.totalPages || 0);
    } catch (err: any) {
      addToast('error', 'Database Error', err.message || ERROR_MESSAGES.DATABASE_FETCH_FAILED);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchRecords();
  }, [page, search]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
          <div className="card-title" style={{ margin: 0 }}>
            <Database className="text-cyan-500" size={20} />
            <span>Database Records Explorer (`csv_records`)</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
            <div style={{ position: 'relative', width: '260px' }}>
              <input
                type="text"
                className="form-input"
                style={{ width: '100%', paddingLeft: '2.2rem' }}
                placeholder="Search username, email, city..."
                value={search}
                onChange={e => { setSearch(e.target.value); setPage(0); }}
              />
              <Search size={16} className="text-muted" style={{ position: 'absolute', left: '0.8rem', top: '50%', transform: 'translateY(-50%)' }} />
            </div>

            <button onClick={fetchRecords} className="btn btn-outline">
              <RefreshCw size={16} className={isLoading ? 'animate-spin' : ''} />
            </button>
          </div>
        </div>

        {/* Total Records Counter Bar */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '1rem', fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
          <div>Total Database Records: <strong style={{ color: 'var(--accent-cyan)' }}>{totalElements.toLocaleString()}</strong></div>
          <div>Page <strong>{page + 1}</strong> of <strong>{totalPages || 1}</strong></div>
        </div>

        {/* Records Table */}
        <div className="table-container" style={{ marginTop: '1rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Username</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Age / Gender</th>
                <th>City / Country</th>
                <th>Tax ID</th>
                <th>Balance</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {records.length === 0 ? (
                <tr>
                  <td colSpan={9} style={{ textAlign: 'center', padding: '2.5rem', color: 'var(--text-muted)' }}>
                    No database records found in `csv_records` table. Run a benchmark strategy to populate records.
                  </td>
                </tr>
              ) : (
                records.map(rec => (
                  <tr key={rec.id}>
                    <td style={{ fontWeight: 700, fontFamily: 'monospace' }}>#{rec.id}</td>
                    <td style={{ fontWeight: 600 }}>{rec.username}</td>
                    <td>{`${rec.firstName || ''} ${rec.fatherLastName || ''} ${rec.motherLastName || ''}`.trim()}</td>
                    <td style={{ color: 'var(--text-secondary)' }}>{rec.email}</td>
                    <td>{rec.age} / {rec.gender}</td>
                    <td>{rec.city}, {rec.countryCode}</td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{rec.taxId}</td>
                    <td style={{ color: 'var(--accent-emerald)', fontWeight: 600 }}>
                      ${rec.accountBalance ? Number(rec.accountBalance).toFixed(2) : '0.00'}
                    </td>
                    <td>
                      <span className={`badge badge-${(rec.status || 'VALID').toLowerCase()}`}>
                        {rec.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination Navigation */}
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1rem' }}>
          <button 
            className="btn btn-outline" 
            disabled={page === 0 || isLoading} 
            onClick={() => setPage(p => Math.max(0, p - 1))}
          >
            <ChevronLeft size={16} /> Previous
          </button>

          <button 
            className="btn btn-outline" 
            disabled={page + 1 >= totalPages || isLoading} 
            onClick={() => setPage(p => p + 1)}
          >
            Next <ChevronRight size={16} />
          </button>
        </div>
      </div>
    </div>
  );
};
