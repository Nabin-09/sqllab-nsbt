import React, { useState } from 'react';

export const SqlEditor = ({ value, onChange, placeholder, ddlScript, seedScript }) => {
  const [showSchema, setShowSchema] = useState(false);

  const formatQuery = () => {
    if (!value) return;
    const keywords = ['SELECT', 'FROM', 'WHERE', 'JOIN', 'ON', 'GROUP BY', 'HAVING', 'ORDER BY', 'LIMIT', 'AND', 'OR', 'INNER', 'LEFT', 'RIGHT'];
    let formatted = value;
    keywords.forEach(kw => {
      const reg = new RegExp(`\\b${kw}\\b`, 'gi');
      formatted = formatted.replace(reg, kw.toUpperCase());
    });
    onChange(formatted);
  };

  return (
    <div className="sql-editor-container">
      <div className="sql-editor-toolbar">
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--accent-cyan)' }}>SQL Console</span>
          {(ddlScript || seedScript) && (
            <button
              type="button"
              className="btn btn-secondary"
              style={{ padding: '4px 10px', fontSize: '0.75rem' }}
              onClick={() => setShowSchema(!showSchema)}
            >
              {showSchema ? 'Hide Schema' : 'View Demo Tables'}
            </button>
          )}
        </div>
        <button
          type="button"
          className="btn btn-secondary"
          style={{ padding: '4px 10px', fontSize: '0.75rem' }}
          onClick={formatQuery}
        >
          Format SQL
        </button>
      </div>

      {showSchema && (ddlScript || seedScript) && (
        <div style={{ background: '#020617', padding: '12px 16px', borderBottom: '1px solid var(--border-color)', fontSize: '0.8rem' }}>
          {ddlScript && (
            <div style={{ marginBottom: '8px' }}>
              <strong style={{ color: 'var(--accent-amber)' }}>DDL Schema:</strong>
              <pre style={{ color: '#94a3b8', fontFamily: 'var(--font-mono)', whiteSpace: 'pre-wrap', marginTop: '4px' }}>{ddlScript}</pre>
            </div>
          )}
          {seedScript && (
            <div>
              <strong style={{ color: 'var(--accent-emerald)' }}>Seed Sample Data:</strong>
              <pre style={{ color: '#94a3b8', fontFamily: 'var(--font-mono)', whiteSpace: 'pre-wrap', marginTop: '4px' }}>{seedScript}</pre>
            </div>
          )}
        </div>
      )}

      <textarea
        className="sql-textarea"
        value={value || ''}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder || 'Write your SELECT query here... e.g. SELECT * FROM students;'}
        rows={6}
      />
    </div>
  );
};
