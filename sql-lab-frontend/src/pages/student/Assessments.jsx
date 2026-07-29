import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { studentApi } from '../../api/studentApi';

export const StudentAssessments = () => {
  const [assessments, setAssessments] = useState([]);

  useEffect(() => {
    studentApi.getAssessments().then(res => setAssessments(res.data)).catch(console.error);
  }, []);

  const handleStart = async (assessmentId) => {
    try {
      await studentApi.startAssessment(assessmentId);
      window.location.href = `/student/assessments/${assessmentId}`;
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to start assessment.');
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/student/assessments" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>Timed Assessment Exams</h1>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '20px' }}>
          {assessments.map(ax => (
            <div key={ax.assessmentId} className="glass-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
                  <span className={`badge ${ax.status === 'ACTIVE' ? 'badge-success' : ax.status === 'ENDED' ? 'badge-danger' : 'badge-warning'}`}>
                    {ax.status}
                  </span>
                </div>

                <h3 style={{ fontSize: '1.15rem', marginBottom: '8px' }}>{ax.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '8px' }}>
                  Start: {new Date(ax.startTime).toLocaleString()}
                </p>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '16px' }}>
                  End: {new Date(ax.endTime).toLocaleString()}
                </p>
              </div>

              {ax.isSubmitted ? (
                <div style={{ padding: '10px', background: 'rgba(16,185,129,0.1)', borderRadius: '8px', textAlign: 'center', color: 'var(--accent-emerald)', fontWeight: 600 }}>
                  Submitted (Score: {ax.submission?.totalScore} Marks)
                </div>
              ) : ax.status === 'ACTIVE' ? (
                <button className="btn btn-primary" style={{ justifyContent: 'center' }} onClick={() => handleStart(ax.assessmentId)}>
                  {ax.isStarted ? 'Resume Exam Attempt' : 'Enter Assessment Exam'}
                </button>
              ) : (
                <button className="btn btn-secondary" disabled style={{ justifyContent: 'center', opacity: 0.6 }}>
                  {ax.status === 'UPCOMING' ? 'Window Not Open Yet' : 'Assessment Expired'}
                </button>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
