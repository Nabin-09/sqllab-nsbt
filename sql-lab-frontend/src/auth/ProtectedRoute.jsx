import React from 'react';
import { useAuth } from './AuthContext';

export const ProtectedRoute = ({ children, allowedRole }) => {
  const { user, token } = useAuth();

  if (!token || !user) {
    window.location.href = '/login';
    return null;
  }

  if (allowedRole && user.role !== allowedRole) {
    return (
      <div style={{ padding: '40px', textAlign: 'center', color: 'var(--accent-rose)' }}>
        <h2>403 - Access Forbidden</h2>
        <p>You do not have required permissions ({allowedRole}) to view this page.</p>
      </div>
    );
  }

  return children;
};
