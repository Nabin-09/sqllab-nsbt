import React from 'react';
import { useAuth } from '../../auth/AuthContext';

export const Sidebar = ({ currentPath }) => {
  const { user, logout } = useAuth();
  const isInstructor = user?.role === 'INSTRUCTOR';

  const instructorNav = [
    { name: 'Dashboard', path: '/instructor' },
    { name: 'Batches', path: '/instructor/batches' },
    { name: 'Students & Roster', path: '/instructor/students' },
    { name: 'Question Bank', path: '/instructor/questions' },
    { name: 'Create Assignment', path: '/instructor/assignments/create' },
    { name: 'Create Assessment', path: '/instructor/assessments/create' },
    { name: 'Submissions Review', path: '/instructor/submissions' },
  ];

  const studentNav = [
    { name: 'Dashboard', path: '/student' },
    { name: 'Assignments', path: '/student/assignments' },
    { name: 'Assessments', path: '/student/assessments' },
    { name: 'Profile', path: '/student/profile' },
  ];

  const navItems = isInstructor ? instructorNav : studentNav;

  return (
    <div className="sidebar">
      <div className="sidebar-logo">⚡ SQL Lab</div>
      
      <div style={{ flex: 1 }}>
        {navItems.map((item) => (
          <a
            key={item.path}
            href={item.path}
            className={`nav-item ${currentPath === item.path ? 'active' : ''}`}
          >
            {item.name}
          </a>
        ))}
      </div>

      <div style={{ paddingTop: '16px', borderTop: '1px solid var(--border-color)' }}>
        <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '8px' }}>
          Logged in as: <strong style={{ color: 'var(--text-main)' }}>{user?.name}</strong> ({user?.role})
        </div>
        <button className="btn btn-secondary" style={{ width: '100%' }} onClick={logout}>
          Logout
        </button>
      </div>
    </div>
  );
};
