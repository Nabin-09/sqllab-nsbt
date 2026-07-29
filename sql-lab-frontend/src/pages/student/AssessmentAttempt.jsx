import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { SqlEditor } from '../../components/editor/SqlEditor';
import { CountdownTimer } from '../../components/timer/CountdownTimer';
import { studentApi } from '../../api/studentApi';

export const AssessmentAttempt = () => {
  const assessmentId = window.location.pathname.split('/').pop();
  const [assessment, setAssessment] = useState(null);
  const [answers, setAnswers] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);

  useEffect(() => {
    studentApi.startAssessment(assessmentId).then(res => {
      setAssessment(res.data);
      const initial = {};
      res.data.questions?.forEach(q => {
        initial[q.questionId] = { questionId: q.questionId, mcqOptionId: null, studentQuery: '' };
      });
      setAnswers(initial);
    }).catch(err => {
      alert(err.response?.data?.error || 'Cannot open assessment.');
      window.location.href = '/student/assessments';
    });
  }, [assessmentId]);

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

  const handleSubmit = async (isAuto = false) => {
    if (submitting || result) return;
    setSubmitting(true);
    try {
      const payload = { answers: Object.values(answers) };
      const res = await studentApi.submitAssessment(assessmentId, payload);
      setResult(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setSubmitting(false);
    }
  };

  if (!assessment) return <div style={{ color: '#fff', padding: '40px' }}>Loading assessment exam portal...</div>;

  return (
    <div className="app-container">
      <Sidebar currentPath="/student/assessments" />
      <div className="main-content">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
          <div>
            <h1 style={{ fontSize: '1.8rem', fontWeight: 700 }}>{assessment.title}</h1>
            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Proctored Assessment Session</span>
          </div>

          {!result && (
            <CountdownTimer
              endTime={assessment.endTime}
              onTimeUp={() => handleSubmit(true)}
            />
          )}
        </div>

        {result ? (
          <div className="glass-card">
            <h2 style={{ color: 'var(--accent-emerald)', marginBottom: '16px' }}>🏆 Exam Attempt Submitted & Recorded!</h2>
            <div style={{ fontSize: '1.5rem', fontWeight: 700, marginBottom: '16px' }}>
              Final Auto Score: {result.totalScore} Marks
            </div>
            <p style={{ color: 'var(--text-muted)', marginBottom: '20px' }}>
              Submission Mode: {result.isAutoSubmitted ? 'Automatic System Submission at Window Close' : 'Manual Student Submission'}
            </p>
            <a href="/student/assessments" className="btn btn-primary">Return to Assessments</a>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
            {assessment.questions?.map((q, index) => (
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

            <button
              type="button"
              className="btn btn-primary"
              style={{ padding: '14px 28px', fontSize: '1rem', alignSelf: 'flex-start' }}
              onClick={() => handleSubmit(false)}
              disabled={submitting}
            >
              {submitting ? 'Submitting & Scored...' : 'Final Submit Assessment'}
            </button>
          </div>
        )}
      </div>
    </div>
  );
};
