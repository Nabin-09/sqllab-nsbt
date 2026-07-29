import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { studentApi } from '../../api/studentApi';

export const StudentProfile = () => {
  const [profile, setProfile] = useState(null);

  useEffect(() => {
    studentApi.getProfile().then(res => setProfile(res.data)).catch(console.error);
  }, []);

  return (
    <div className="app-container">
      <Sidebar currentPath="/student/profile" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '24px' }}>My Account Profile</h1>

        {profile && (
          <div className="glass-card" style={{ maxWidth: '500px' }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <div>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Full Name</span>
                <div style={{ fontSize: '1.1rem', fontWeight: 600 }}>{profile.name}</div>
              </div>

              <div>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Email Address</span>
                <div style={{ fontSize: '1rem' }}>{profile.email}</div>
              </div>

              <div>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Assigned Batch</span>
                <div style={{ marginTop: '4px' }}>
                  <span className="badge badge-info">{profile.batchName || 'Unassigned'}</span>
                </div>
              </div>

              <div>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Roll Number</span>
                <div style={{ fontFamily: 'var(--font-mono)' }}>{profile.rollNo || 'N/A'}</div>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
