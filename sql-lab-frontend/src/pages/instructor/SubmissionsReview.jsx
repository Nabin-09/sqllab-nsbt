import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { Modal } from '../../components/common/Modal';
import { instructorApi } from '../../api/instructorApi';

export const SubmissionsReview = () => {
  const [batches, setBatches] = useState([]);
  const [selectedBatch, setSelectedBatch] = useState('');
  const [mode, setMode] = useState('ASSIGNMENT'); // ASSIGNMENT or ASSESSMENT
  const [items, setItems] = useState([]);
  const [selectedItemId, setSelectedItemId] = useState('');
  const [submissions, setSubmissions] = useState([]);

  // Score Override Modal State
  const [overrideModalOpen, setOverrideModalOpen] = useState(false);
  const [activeAnswer, setActiveAnswer] = useState(null);
  const [newScore, setNewScore] = useState('');
  const [reason, setReason] = useState('');

  useEffect(() => {
    const loadBatches = async () => {
      try {
        const res = await instructorApi.getBatches();
        setBatches(res.data);
      } catch (err) {
        console.error(err);
      }
    };
    loadBatches();
  }, []);

  const handleFetchSubmissions = async () => {
    if (!selectedItemId) return;
    try {
      if (mode === 'ASSIGNMENT') {
        const res = await instructorApi.getAssignmentSubmissions(selectedItemId);
        setSubmissions(res.data);
      } else {
        const res = await instructorApi.getAssessmentSubmissions(selectedItemId);
        setSubmissions(res.data);
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => { handleFetchSubmissions(); }, [selectedItemId, mode]);

  const openOverride = (answer) => {
    setActiveAnswer(answer);
    setNewScore(answer.score);
    setReason(answer.overrideReason || '');
    setOverrideModalOpen(true);
  };

  const handleSaveOverride = async (e) => {
    e.preventDefault();
    try {
      if (mode === 'ASSIGNMENT') {
        await instructorApi.overrideAssignmentScore(activeAnswer.answerId, Number(newScore), reason);
      } else {
        await instructorApi.overrideAssessmentScore(activeAnswer.answerId, Number(newScore), reason);
      }
      setOverrideModalOpen(false);
      handleFetchSubmissions();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to override score.');
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor/submissions" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Submissions & Grade Override Center</h1>

        <div className="glass-card" style={{ marginBottom: '24px' }}>
          <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap', alignItems: 'center' }}>
            <div>
              <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '4px' }}>Mode</label>
              <select className="input-field" style={{ width: '160px' }} value={mode} onChange={e => { setMode(e.target.value); setSelectedItemId(''); }}>
                <option value="ASSIGNMENT">Assignments</option>
                <option value="ASSESSMENT">Assessments</option>
              </select>
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '4px' }}>Target Item ID</label>
              <input
                type="number"
                className="input-field"
                style={{ width: '200px' }}
                placeholder="Enter Assignment/Assessment ID"
                value={selectedItemId}
                onChange={e => setSelectedItemId(e.target.value)}
              />
            </div>

            <button className="btn btn-primary" style={{ marginTop: '20px' }} onClick={handleFetchSubmissions}>
              Load Submissions
            </button>
          </div>
        </div>

        {/* Submissions List */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
          {submissions.map(sub => (
            <div key={sub.submissionId} className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
                <div>
                  <h3 style={{ fontSize: '1.1rem' }}>{sub.studentName} <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>({sub.studentEmail})</span></h3>
                  <span style={{ fontSize: '0.8rem', color: 'var(--text-dark)' }}>Roll No: {sub.rollNo || 'N/A'} | Submitted: {sub.submittedAt ? new Date(sub.submittedAt).toLocaleString() : 'Not yet'}</span>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div style={{ fontSize: '1.4rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>
                    {sub.totalScore} Marks
                  </div>
                  <span className={`badge ${sub.evaluationStatus === 'MANUAL_OVERRIDE' ? 'badge-warning' : 'badge-success'}`}>
                    {sub.evaluationStatus}
                  </span>
                </div>
              </div>

              {/* Answers Breakdown */}
              <div style={{ marginTop: '16px', paddingTop: '16px', borderTop: '1px solid var(--border-color)' }}>
                <h4 style={{ fontSize: '0.95rem', color: 'var(--accent-cyan)', marginBottom: '12px' }}>Question Answers & Evaluation</h4>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  {sub.answers?.map(ans => (
                    <div key={ans.answerId} style={{ padding: '12px', background: 'rgba(0,0,0,0.3)', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '6px' }}>
                        <strong style={{ fontSize: '0.9rem' }}>{ans.questionTitle}</strong>
                        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                          <span style={{ fontSize: '0.85rem' }}>Auto Score: <strong>{ans.autoScore}</strong> / {ans.maxMarks}</span>
                          <span style={{ fontSize: '0.85rem', color: 'var(--accent-emerald)' }}>Final Score: <strong>{ans.score}</strong></span>
                          <button className="btn btn-secondary" style={{ padding: '2px 8px', fontSize: '0.75rem' }} onClick={() => openOverride(ans)}>
                            ✏️ Override
                          </button>
                        </div>
                      </div>

                      {ans.studentQuery && (
                        <div>
                          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Student Submitted SQL:</span>
                          <pre style={{ background: '#090d16', padding: '8px', borderRadius: '6px', fontFamily: 'var(--font-mono)', fontSize: '0.8rem', color: '#38bdf8', marginTop: '4px' }}>
                            {ans.studentQuery}
                          </pre>
                        </div>
                      )}

                      {ans.mcqOptionText && (
                        <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                          Selected MCQ Choice: <strong style={{ color: '#fff' }}>{ans.mcqOptionText}</strong>
                        </div>
                      )}

                      {ans.overrideReason && (
                        <div style={{ marginTop: '6px', fontSize: '0.8rem', color: 'var(--accent-amber)' }}>
                          ⚠️ Grade Overridden by {ans.overrideByName}: "{ans.overrideReason}"
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Modal for Score Override */}
        <Modal isOpen={overrideModalOpen} onClose={() => setOverrideModalOpen(false)} title="Override Question Score">
          {activeAnswer && (
            <form onSubmit={handleSaveOverride} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <div>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Question:</span>
                <p style={{ fontWeight: 600, marginTop: '2px' }}>{activeAnswer.questionTitle}</p>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-dark)' }}>Original Auto-Score: {activeAnswer.autoScore} / {activeAnswer.maxMarks}</span>
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>New Override Marks</label>
                <input
                  type="number"
                  step="0.5"
                  className="input-field"
                  value={newScore}
                  onChange={e => setNewScore(e.target.value)}
                  required
                />
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Override Reason Audit Note</label>
                <textarea
                  className="input-field"
                  rows={3}
                  value={reason}
                  onChange={e => setReason(e.target.value)}
                  placeholder="e.g. Partial credit granted for syntax approach."
                  required
                />
              </div>

              <button type="submit" className="btn btn-primary">Save Score Override</button>
            </form>
          )}
        </Modal>
      </div>
    </div>
  );
};
