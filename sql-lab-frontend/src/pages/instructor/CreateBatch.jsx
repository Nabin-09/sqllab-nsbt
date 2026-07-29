import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { instructorApi } from '../../api/instructorApi';

export const CreateBatch = () => {
  const [batchName, setBatchName] = useState('');
  const [batches, setBatches] = useState([]);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const fetchBatches = async () => {
    try {
      const res = await instructorApi.getBatches();
      setBatches(res.data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => { fetchBatches(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!batchName.trim()) return;
    setLoading(true);
    setMessage('');
    try {
      await instructorApi.createBatch(batchName);
      setMessage('Batch created successfully!');
      setBatchName('');
      fetchBatches();
    } catch (err) {
      setMessage(err.response?.data?.error || 'Failed to create batch.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor/batches" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Batch Management</h1>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Create New Batch</h3>
            {message && <div style={{ marginBottom: '12px', padding: '10px', borderRadius: '6px', background: 'rgba(16,185,129,0.15)', color: 'var(--accent-emerald)', fontSize: '0.85rem' }}>{message}</div>}
            
            <form onSubmit={handleCreate} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Batch Name</label>
                <input
                  type="text"
                  className="input-field"
                  value={batchName}
                  onChange={(e) => setBatchName(e.target.value)}
                  placeholder="e.g. CS2026-DBMS-SECTION-A"
                  required
                />
              </div>

              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Creating...' : 'Create Batch'}
              </button>
            </form>
          </div>

          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Existing Batches ({batches.length})</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
              {batches.map(b => (
                <div key={b.batchId} style={{ padding: '12px', background: 'rgba(255,255,255,0.03)', borderRadius: '8px', border: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between' }}>
                  <span style={{ fontWeight: 600 }}>{b.batchName}</span>
                  <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>ID #{b.batchId}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
