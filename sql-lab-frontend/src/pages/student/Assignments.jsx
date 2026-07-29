import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { studentApi } from '../../api/studentApi';

export const StudentAssignments = () => {
  const [assignments, setAssignments] = useState([]);

  useEffect(() => {
    studentApi.getAssignments().then(res => setAssignments(res.data)).catch(console.error);
  }, []);

  return (
    <div className="app-container">
      <Sidebar currentPath="/student/assignments" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>My Class Assignments</h1>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '20px' }}>
          {assignments.map(a => (
            <div key={a.assignmentId} className="glass-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
                  <span className={`badge ${a.isSubmitted ? 'badge-success' : 'badge-warning'}`}>
                    {a.isSubmitted ? 'SUBMITTED' : 'PENDING'}
                  </span>
                  <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Due: {new Date(a.deadline).toLocaleDateString()}</span>
                </div>
                <h3 style={{ fontSize: '1.15rem', marginBottom: '8px' }}>{a.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '16px' }}>{a.instructions || 'No specific instructions provided.'}</p>
              </div>

              {a.isSubmitted ? (
                <div style={{ padding: '10px', background: 'rgba(16,185,129,0.1)', borderRadius: '8px', textAlign: 'center', color: 'var(--accent-emerald)', fontWeight: 600 }}>
                  Scored: {a.submission?.totalScore} Marks
                </div>
              ) : (
                <a href={`/student/assignments/${a.assignmentId}`} className="btn btn-primary" style={{ justifyContent: 'center' }}>
                  Start Assignment
                </a>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
