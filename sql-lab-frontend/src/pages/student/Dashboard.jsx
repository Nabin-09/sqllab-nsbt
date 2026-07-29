import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { studentApi } from '../../api/studentApi';

export const StudentDashboard = () => {
  const [assignments, setAssignments] = useState([]);
  const [assessments, setAssessments] = useState([]);
  const [profile, setProfile] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [asRes, axRes, pRes] = await Promise.all([
          studentApi.getAssignments(),
          studentApi.getAssessments(),
          studentApi.getProfile()
        ]);
        setAssignments(asRes.data);
        setAssessments(axRes.data);
        setProfile(pRes.data);
      } catch (err) {
        console.error(err);
      }
    };
    fetchData();
  }, []);

  return (
    <div className="app-container">
      <Sidebar currentPath="/student" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '8px' }}>Welcome back, {profile?.name}!</h1>
        <p style={{ color: 'var(--text-muted)', marginBottom: '24px' }}>
          Batch: <strong style={{ color: 'var(--accent-cyan)' }}>{profile?.batchName || 'Unassigned'}</strong> | Roll No: {profile?.rollNo || 'N/A'}
        </p>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
          {/* Active Assignments */}
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>📚 My Assignments ({assignments.length})</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {assignments.map(a => (
                <div key={a.assignmentId} style={{ padding: '12px', background: 'rgba(255,255,255,0.03)', borderRadius: '8px', border: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <div style={{ fontWeight: 600 }}>{a.title}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Deadline: {new Date(a.deadline).toLocaleString()}</div>
                  </div>
                  {a.isSubmitted ? (
                    <span className="badge badge-success">Submitted ({a.submission?.totalScore} Marks)</span>
                  ) : (
                    <a href={`/student/assignments/${a.assignmentId}`} className="btn btn-primary" style={{ padding: '4px 10px', fontSize: '0.8rem' }}>Open</a>
                  )}
                </div>
              ))}
            </div>
          </div>

          {/* Timed Assessments */}
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', marginBottom: '16px' }}>🏆 Scheduled Assessments ({assessments.length})</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {assessments.map(ax => (
                <div key={ax.assessmentId} style={{ padding: '12px', background: 'rgba(255,255,255,0.03)', borderRadius: '8px', border: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <div style={{ fontWeight: 600 }}>{ax.title}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      Window: {new Date(ax.startTime).toLocaleTimeString()} - {new Date(ax.endTime).toLocaleTimeString()}
                    </div>
                  </div>
                  <span className={`badge ${ax.status === 'ACTIVE' ? 'badge-success' : ax.status === 'ENDED' ? 'badge-danger' : 'badge-warning'}`}>
                    {ax.status}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
