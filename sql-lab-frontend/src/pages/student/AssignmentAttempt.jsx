import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { SqlEditor } from '../../components/editor/SqlEditor';
import { studentApi } from '../../api/studentApi';

export const AssignmentAttempt = () => {
  const assignmentId = window.location.pathname.split('/').pop();
  const [assignment, setAssignment] = useState(null);
  const [answers, setAnswers] = useState({}); // { [qId]: { mcqOptionId, studentQuery } }
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);

  useEffect(() => {
    studentApi.getAssignmentDetails(assignmentId).then(res => {
      setAssignment(res.data);
      const initial = {};
      res.data.questions?.forEach(q => {
        initial[q.questionId] = { questionId: q.questionId, mcqOptionId: null, studentQuery: '' };
      });
      setAnswers(initial);
    }).catch(console.error);
  }, [assignmentId]);

  const handleMcqChange = (qId, optionId) => {
    setAnswers(prev => ({
      ...prev,
      [qId]: { ...prev[qId], mcqOptionId: optionId }
    }));
  };

  const handleSqlChange = (qId, sql) => {
    setAnswers(prev => ({
      ...prev,
      [qId]: { ...prev[qId], studentQuery: sql }
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const payload = {
        answers: Object.values(answers)
      };
      const res = await studentApi.submitAssignment(assignmentId, payload);
      setResult(res.data);
    } catch (err) {
      alert(err.response?.data?.error || 'Submission failed.');
    } finally {
      setSubmitting(false);
    }
  };

  if (!assignment) return <div style={{ color: '#fff', padding: '40px' }}>Loading assignment...</div>;

  return (
    <div className="app-container">
      <Sidebar currentPath="/student/assignments" />
      <div className="main-content">
        <h1 style={{ fontSize: '1.8rem', fontWeight: 700, marginBottom: '8px' }}>{assignment.title}</h1>
        <p style={{ color: 'var(--text-muted)', marginBottom: '24px' }}>Deadline: {new Date(assignment.deadline).toLocaleString()}</p>

        {result ? (
          <div className="glass-card">
            <h2 style={{ color: 'var(--accent-emerald)', marginBottom: '16px' }}>🎉 Assignment Submitted & Evaluated!</h2>
            <div style={{ fontSize: '1.5rem', fontWeight: 700, marginBottom: '16px' }}>
              Your Score: {result.totalScore} Marks
            </div>
            <a href="/student/assignments" className="btn btn-primary">Return to Assignments</a>
          </div>
        ) : (
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
            {assignment.questions?.map((q, index) => (
              <div key={q.questionId} className="glass-card">
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
                  <span style={{ fontWeight: 600, color: 'var(--accent-cyan)' }}>Question {index + 1} ({q.questionType})</span>
                  <span className="badge badge-success">{q.marks} Marks</span>
                </div>
                
                <h3 style={{ fontSize: '1.1rem', marginBottom: '8px' }}>{q.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>{q.description}</p>

                {q.questionType === 'MCQ' && (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                    {q.options?.map(opt => (
                      <label key={opt.optionId} style={{ display: 'flex', alignItems: 'center', gap: '8px', cursor: 'pointer', padding: '8px 12px', background: 'rgba(255,255,255,0.03)', borderRadius: '6px' }}>
                        <input
                          type="radio"
                          name={`mcq_${q.questionId}`}
                          checked={answers[q.questionId]?.mcqOptionId === opt.optionId}
                          onChange={() => handleMcqChange(q.questionId, opt.optionId)}
                        />
                        <span>{opt.optionText}</span>
                      </label>
                    ))}
                  </div>
                )}

                {q.questionType === 'SQL_QUERY' && (
                  <SqlEditor
                    value={answers[q.questionId]?.studentQuery || ''}
                    onChange={(sql) => handleSqlChange(q.questionId, sql)}
                    ddlScript={q.ddlScript}
                    seedScript={q.seedScript}
                  />
                )}
              </div>
            ))}

            <button type="submit" className="btn btn-primary" style={{ padding: '14px 28px', fontSize: '1rem', alignSelf: 'flex-start' }} disabled={submitting}>
              {submitting ? 'Evaluating Submission...' : 'Submit Assignment Answers'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
