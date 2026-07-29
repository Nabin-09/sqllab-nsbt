import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { instructorApi } from '../../api/instructorApi';

export const InstructorDashboard = () => {
  const [batches, setBatches] = useState([]);
  const [students, setStudents] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [bRes, sRes, qRes] = await Promise.all([
          instructorApi.getBatches(),
          instructorApi.getStudents(),
          instructorApi.getQuestions({ size: 100 }),
        ]);
        setBatches(bRes.data);
        setStudents(sRes.data);
        setQuestions(qRes.data.content || []);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Instructor Command Center</h1>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '20px', marginBottom: '32px' }}>
          <div className="glass-card">
            <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Active Batches</span>
            <div style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--accent-cyan)', marginTop: '8px' }}>{batches.length}</div>
          </div>

          <div className="glass-card">
            <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Total Enrolled Students</span>
            <div style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--accent-emerald)', marginTop: '8px' }}>{students.length}</div>
          </div>

          <div className="glass-card">
            <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Question Bank Library</span>
            <div style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--accent-secondary)', marginTop: '8px' }}>{questions.length}</div>
          </div>
        </div>

        <h2 style={{ fontSize: '1.25rem', marginBottom: '16px' }}>Quick Actions</h2>
        <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap', marginBottom: '32px' }}>
          <a href="/instructor/batches" className="btn btn-primary">➕ Create New Batch</a>
          <a href="/instructor/students" className="btn btn-secondary">👥 Add / Import Students</a>
          <a href="/instructor/questions" className="btn btn-secondary">📝 Build Question Bank</a>
          <a href="/instructor/assignments/create" className="btn btn-secondary">📚 Publish Assignment</a>
          <a href="/instructor/assessments/create" className="btn btn-secondary">🏆 Schedule Assessment</a>
        </div>

        <div className="glass-card">
          <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Recent Batches Roster</h3>
          {batches.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No batches created yet. Click "Create New Batch" to get started.</p>
          ) : (
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.9rem' }}>
              <thead>
                <tr style={{ borderBottom: '1px solid var(--border-color)', color: 'var(--text-muted)' }}>
                  <th style={{ padding: '12px' }}>ID</th>
                  <th style={{ padding: '12px' }}>Batch Name</th>
                  <th style={{ padding: '12px' }}>Created Date</th>
                </tr>
              </thead>
              <tbody>
                {batches.map(b => (
                  <tr key={b.batchId} style={{ borderBottom: '1px solid var(--border-color)' }}>
                    <td style={{ padding: '12px' }}>#{b.batchId}</td>
                    <td style={{ padding: '12px', fontWeight: 600 }}>{b.batchName}</td>
                    <td style={{ padding: '12px', color: 'var(--text-muted)' }}>{new Date(b.createdAt).toLocaleDateString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};
