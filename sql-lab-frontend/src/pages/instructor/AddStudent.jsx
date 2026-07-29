import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { instructorApi } from '../../api/instructorApi';

export const AddStudent = () => {
  const [batches, setBatches] = useState([]);
  const [selectedBatch, setSelectedBatch] = useState('');
  const [students, setStudents] = useState([]);

  // Single Student Form
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [rollNo, setRollNo] = useState('');
  const [singleBatchId, setSingleBatchId] = useState('');

  // Bulk Upload
  const [file, setFile] = useState(null);
  const [bulkBatchId, setBulkBatchId] = useState('');
  const [uploadResult, setUploadResult] = useState(null);

  const [message, setMessage] = useState('');

  const loadData = async () => {
    try {
      const [bRes, sRes] = await Promise.all([
        instructorApi.getBatches(),
        instructorApi.getStudents(selectedBatch || null)
      ]);
      setBatches(bRes.data);
      setStudents(sRes.data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => { loadData(); }, [selectedBatch]);

  const handleAddSingle = async (e) => {
    e.preventDefault();
    setMessage('');
    try {
      await instructorApi.addStudent({ name, email, password, batchId: singleBatchId || null, rollNo });
      setMessage('Student added successfully!');
      setName(''); setEmail(''); setPassword(''); setRollNo('');
      loadData();
    } catch (err) {
      setMessage(err.response?.data?.error || 'Failed to add student.');
    }
  };

  const handleBulkUpload = async (e) => {
    e.preventDefault();
    if (!file) return;
    setUploadResult(null);
    try {
      const formData = new FormData();
      formData.append('file', file);
      if (bulkBatchId) formData.append('batchId', bulkBatchId);

      const res = await instructorApi.bulkUploadStudents(formData);
      setUploadResult(res.data);
      loadData();
    } catch (err) {
      alert(err.response?.data?.error || 'Excel upload failed.');
    }
  };

  const handleReassign = async (studentId, newBatchId) => {
    try {
      await instructorApi.reassignBatch(studentId, newBatchId ? Number(newBatchId) : null);
      loadData();
    } catch (err) {
      alert('Failed to reassign batch.');
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor/students" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Student Management & Roster</h1>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px', marginBottom: '32px' }}>
          {/* Add Single Student */}
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Add Student Individually</h3>
            {message && <div style={{ marginBottom: '12px', padding: '10px', borderRadius: '6px', background: 'rgba(16,185,129,0.15)', color: 'var(--accent-emerald)', fontSize: '0.85rem' }}>{message}</div>}
            
            <form onSubmit={handleAddSingle} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <input type="text" className="input-field" placeholder="Student Name" value={name} onChange={e => setName(e.target.value)} required />
              <input type="email" className="input-field" placeholder="Email Address" value={email} onChange={e => setEmail(e.target.value)} required />
              <input type="password" className="input-field" placeholder="Initial Password (default: student123)" value={password} onChange={e => setPassword(e.target.value)} />
              <input type="text" className="input-field" placeholder="Roll Number (e.g. 21CS045)" value={rollNo} onChange={e => setRollNo(e.target.value)} />
              
              <select className="input-field" value={singleBatchId} onChange={e => setSingleBatchId(e.target.value)}>
                <option value="">Assign Batch (Optional)</option>
                {batches.map(b => <option key={b.batchId} value={b.batchId}>{b.batchName}</option>)}
              </select>

              <button type="submit" className="btn btn-primary">Add Student</button>
            </form>
          </div>

          {/* Bulk Excel Upload */}
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Excel Bulk Import (.xlsx)</h3>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '12px' }}>
              Upload an Excel file with columns: <strong>Name | Email | Roll No</strong>
            </p>

            <form onSubmit={handleBulkUpload} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <select className="input-field" value={bulkBatchId} onChange={e => setBulkBatchId(e.target.value)}>
                <option value="">Assign Target Batch (Optional)</option>
                {batches.map(b => <option key={b.batchId} value={b.batchId}>{b.batchName}</option>)}
              </select>

              <input type="file" accept=".xlsx" className="input-field" onChange={e => setFile(e.target.files[0])} required />

              <button type="submit" className="btn btn-secondary">Upload & Process Excel</button>
            </form>

            {uploadResult && (
              <div style={{ marginTop: '16px', padding: '12px', background: 'rgba(99,102,241,0.1)', borderRadius: '8px', fontSize: '0.85rem' }}>
                <p style={{ color: 'var(--accent-emerald)', fontWeight: 600 }}>Successfully imported: {uploadResult.successCount} students</p>
                {uploadResult.failedRows?.length > 0 && (
                  <div style={{ marginTop: '8px', color: 'var(--accent-rose)' }}>
                    <strong>Failed Rows ({uploadResult.failedRows.length}):</strong>
                    <ul style={{ paddingLeft: '16px', marginTop: '4px' }}>
                      {uploadResult.failedRows.map((f, i) => (
                        <li key={i}>Row {f.rowNum}: {f.reason}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Student Roster Table */}
        <div className="glass-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h3 style={{ fontSize: '1.1rem' }}>Enrolled Students Roster ({students.length})</h3>
            <select className="input-field" style={{ width: '220px' }} value={selectedBatch} onChange={e => setSelectedBatch(e.target.value)}>
              <option value="">All Batches</option>
              {batches.map(b => <option key={b.batchId} value={b.batchId}>{b.batchName}</option>)}
            </select>
          </div>

          <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ borderBottom: '1px solid var(--border-color)', color: 'var(--text-muted)' }}>
                <th style={{ padding: '12px' }}>Roll No</th>
                <th style={{ padding: '12px' }}>Name</th>
                <th style={{ padding: '12px' }}>Email</th>
                <th style={{ padding: '12px' }}>Assigned Batch</th>
                <th style={{ padding: '12px' }}>Reassign Batch</th>
              </tr>
            </thead>
            <tbody>
              {students.map(s => (
                <tr key={s.userId} style={{ borderBottom: '1px solid var(--border-color)' }}>
                  <td style={{ padding: '12px', fontFamily: 'var(--font-mono)' }}>{s.rollNo || 'N/A'}</td>
                  <td style={{ padding: '12px', fontWeight: 600 }}>{s.name}</td>
                  <td style={{ padding: '12px', color: 'var(--text-muted)' }}>{s.email}</td>
                  <td style={{ padding: '12px' }}>
                    <span className="badge badge-info">{s.batchName || 'Unassigned'}</span>
                  </td>
                  <td style={{ padding: '12px' }}>
                    <select
                      className="input-field"
                      style={{ padding: '4px 8px', fontSize: '0.8rem', width: '180px' }}
                      value={s.batchId || ''}
                      onChange={(e) => handleReassign(s.userId, e.target.value)}
                    >
                      <option value="">-- Change Batch --</option>
                      {batches.map(b => <option key={b.batchId} value={b.batchId}>{b.batchName}</option>)}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
