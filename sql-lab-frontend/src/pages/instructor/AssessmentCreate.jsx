import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { instructorApi } from '../../api/instructorApi';

export const AssessmentCreate = () => {
  const [batches, setBatches] = useState([]);
  const [questions, setQuestions] = useState([]);

  const [title, setTitle] = useState('');
  const [batchId, setBatchId] = useState('');
  const [startTime, setStartTime] = useState('');
  const [endTime, setEndTime] = useState('');
  const [selectedQIds, setSelectedQIds] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const [bRes, qRes] = await Promise.all([
          instructorApi.getBatches(),
          instructorApi.getQuestions({ size: 100 }),
        ]);
        setBatches(bRes.data);
        setQuestions(qRes.data.content || []);
      } catch (err) {
        console.error(err);
      }
    };
    load();
  }, []);

  const toggleQuestion = (id) => {
    setSelectedQIds(prev =>
      prev.includes(id) ? prev.filter(q => q !== id) : [...prev, id]
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!batchId || selectedQIds.length === 0) {
      alert('Please select a batch and at least one question.');
      return;
    }
    setLoading(true);
    try {
      await instructorApi.createAssessment({
        title,
        batchId: Number(batchId),
        startTime,
        endTime,
        questionIds: selectedQIds,
      });
      alert('Assessment scheduled successfully!');
      window.location.href = '/instructor';
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to schedule assessment.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor/assessments/create" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Schedule Timed Assessment</h1>

        <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
          <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <h3 style={{ fontSize: '1.1rem' }}>Assessment Window Meta</h3>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Assessment Title</label>
              <input type="text" className="input-field" value={title} onChange={e => setTitle(e.target.value)} placeholder="e.g. Midterm SQL Assessment 2026" required />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Target Batch</label>
              <select className="input-field" value={batchId} onChange={e => setBatchId(e.target.value)} required>
                <option value="">-- Select Batch --</option>
                {batches.map(b => <option key={b.batchId} value={b.batchId}>{b.batchName}</option>)}
              </select>
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Window Start Time</label>
              <input type="datetime-local" className="input-field" value={startTime} onChange={e => setStartTime(e.target.value)} required />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Window End Time</label>
              <input type="datetime-local" className="input-field" value={endTime} onChange={e => setEndTime(e.target.value)} required />
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Scheduling...' : 'Schedule Assessment for Batch'}
            </button>
          </div>

          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>Select Questions ({selectedQIds.length} chosen)</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '10px', maxHeight: '500px', overflowY: 'auto' }}>
              {questions.map(q => {
                const isSelected = selectedQIds.includes(q.questionId);
                return (
                  <div
                    key={q.questionId}
                    onClick={() => toggleQuestion(q.questionId)}
                    style={{
                      padding: '12px',
                      borderRadius: '8px',
                      border: `1px solid ${isSelected ? 'var(--accent-primary)' : 'var(--border-color)'}`,
                      background: isSelected ? 'rgba(99,102,241,0.15)' : 'rgba(255,255,255,0.02)',
                      cursor: 'pointer',
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center'
                    }}
                  >
                    <div>
                      <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{q.title}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Type: {q.questionType} | Marks: {q.marks}</div>
                    </div>
                    <input type="checkbox" checked={isSelected} onChange={() => {}} />
                  </div>
                );
              })}
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};
