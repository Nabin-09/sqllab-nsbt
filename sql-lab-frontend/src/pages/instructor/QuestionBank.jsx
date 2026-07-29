import React, { useState, useEffect } from 'react';
import { Sidebar } from '../../components/common/Sidebar';
import { Modal } from '../../components/common/Modal';
import { SqlEditor } from '../../components/editor/SqlEditor';
import { instructorApi } from '../../api/instructorApi';

export const QuestionBank = () => {
  const [questions, setQuestions] = useState([]);
  const [demoSets, setDemoSets] = useState([]);

  // Question Creation Form State
  const [showQModal, setShowQModal] = useState(false);
  const [qType, setQType] = useState('SQL_QUERY');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [demoSetId, setDemoSetId] = useState('');
  const [correctQuery, setCorrectQuery] = useState('');
  const [orderSensitive, setOrderSensitive] = useState(false);
  const [marks, setMarks] = useState('10');
  const [difficulty, setDifficulty] = useState('MEDIUM');
  const [tags, setTags] = useState('SQL, JOIN');

  // MCQ Options State
  const [mcqOptions, setMcqOptions] = useState([
    { optionText: '', isCorrect: true },
    { optionText: '', isCorrect: false },
  ]);

  // Demo Table Creation Modal State
  const [showDemoModal, setShowDemoModal] = useState(false);
  const [setName, setSetName] = useState('');
  const [ddlScript, setDdlScript] = useState('');
  const [seedScript, setSeedScript] = useState('');

  const loadData = async () => {
    try {
      const [qRes, dRes] = await Promise.all([
        instructorApi.getQuestions({ size: 100 }),
        instructorApi.getDemoTableSets(),
      ]);
      setQuestions(qRes.data.content || []);
      setDemoSets(dRes.data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => { loadData(); }, []);

  const handleCreateDemoSet = async (e) => {
    e.preventDefault();
    try {
      await instructorApi.createDemoTableSet({ setName, ddlScript, seedScript });
      setShowDemoModal(false);
      setSetName(''); setDdlScript(''); setSeedScript('');
      loadData();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to create Demo Dataset.');
    }
  };

  const handleCreateQuestion = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        questionType: qType,
        title,
        description,
        demoSetId: qType === 'SQL_QUERY' && demoSetId ? Number(demoSetId) : null,
        correctQuery: qType === 'SQL_QUERY' ? correctQuery : null,
        orderSensitive,
        marks: Number(marks),
        difficulty,
        tags,
        options: qType === 'MCQ' ? mcqOptions : null,
      };

      await instructorApi.createQuestion(payload);
      setShowQModal(false);
      setTitle(''); setDescription(''); setCorrectQuery('');
      loadData();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to create question.');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this question from bank?')) return;
    try {
      await instructorApi.deleteQuestion(id);
      loadData();
    } catch (err) {
      alert('Failed to delete question.');
    }
  };

  return (
    <div className="app-container">
      <Sidebar currentPath="/instructor/questions" />
      <div className="main-content">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
          <h1 style={{ fontSize: '1.8rem', fontWeight: 700 }}>Question Bank Library</h1>
          <div style={{ display: 'flex', gap: '12px' }}>
            <button className="btn btn-secondary" onClick={() => setShowDemoModal(true)}>
              📁 + Create Demo Dataset
            </button>
            <button className="btn btn-primary" onClick={() => setShowQModal(true)}>
              ➕ Add New Question
            </button>
          </div>
        </div>

        {/* Questions Grid */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '20px' }}>
          {questions.map(q => (
            <div key={q.questionId} className="glass-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px' }}>
                  <span className={`badge ${q.questionType === 'SQL_QUERY' ? 'badge-info' : 'badge-warning'}`}>
                    {q.questionType}
                  </span>
                  <span className="badge badge-success">{q.marks} Marks</span>
                </div>
                <h3 style={{ fontSize: '1.1rem', marginBottom: '8px' }}>{q.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '12px' }}>
                  {q.description.length > 100 ? q.description.substring(0, 100) + '...' : q.description}
                </p>
                {q.demoSetName && (
                  <div style={{ fontSize: '0.8rem', color: 'var(--accent-cyan)', marginBottom: '8px' }}>
                    Dataset: {q.demoSetName}
                  </div>
                )}
              </div>

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingTop: '12px', borderTop: '1px solid var(--border-color)', marginTop: '12px' }}>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-dark)' }}>Tags: {q.tags}</span>
                <button className="btn btn-danger" style={{ padding: '4px 8px', fontSize: '0.75rem' }} onClick={() => handleDelete(q.questionId)}>
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>

        {/* Modal: Create Demo Table Set */}
        <Modal isOpen={showDemoModal} onClose={() => setShowDemoModal(false)} title="Create Shared Sandbox Demo Dataset">
          <form onSubmit={handleCreateDemoSet} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Dataset Name</label>
              <input type="text" className="input-field" value={setName} onChange={e => setSetName(e.target.value)} placeholder="e.g. E-Commerce Customers & Orders" required />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>CREATE TABLE DDL Script</label>
              <textarea className="input-field" style={{ fontFamily: 'var(--font-mono)', minHeight: '100px' }} value={ddlScript} onChange={e => setDdlScript(e.target.value)} placeholder="CREATE TABLE customers (id NUMBER PRIMARY KEY, name VARCHAR2(50));" required />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>INSERT Seed Data Script</label>
              <textarea className="input-field" style={{ fontFamily: 'var(--font-mono)', minHeight: '100px' }} value={seedScript} onChange={e => setSeedScript(e.target.value)} placeholder="INSERT INTO customers VALUES (1, 'Alice');" required />
            </div>

            <button type="submit" className="btn btn-primary">Save Demo Dataset</button>
          </form>
        </Modal>

        {/* Modal: Create Question */}
        <Modal isOpen={showQModal} onClose={() => setShowQModal(false)} title="Add Question to Bank">
          <form onSubmit={handleCreateQuestion} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <div style={{ display: 'flex', gap: '16px' }}>
              <div style={{ flex: 1 }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Type</label>
                <select className="input-field" value={qType} onChange={e => setQType(e.target.value)}>
                  <option value="SQL_QUERY">SQL Query</option>
                  <option value="MCQ">Multiple Choice (MCQ)</option>
                </select>
              </div>
              <div style={{ flex: 1 }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Marks</label>
                <input type="number" className="input-field" value={marks} onChange={e => setMarks(e.target.value)} required />
              </div>
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Title</label>
              <input type="text" className="input-field" value={title} onChange={e => setTitle(e.target.value)} placeholder="e.g. Find Customers with Orders over $500" required />
            </div>

            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Description / Problem Prompt</label>
              <textarea className="input-field" rows={3} value={description} onChange={e => setDescription(e.target.value)} required />
            </div>

            {qType === 'SQL_QUERY' && (
              <>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Attach Demo Dataset</label>
                  <select className="input-field" value={demoSetId} onChange={e => setDemoSetId(e.target.value)} required>
                    <option value="">-- Select Demo Table Set --</option>
                    {demoSets.map(d => <option key={d.demoSetId} value={d.demoSetId}>{d.setName}</option>)}
                  </select>
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '6px', color: 'var(--text-muted)' }}>Reference / Correct SQL Query</label>
                  <SqlEditor value={correctQuery} onChange={setCorrectQuery} placeholder="SELECT * FROM customers WHERE balance > 500;" />
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <input type="checkbox" id="orderSens" checked={orderSensitive} onChange={e => setOrderSensitive(e.target.checked)} />
                  <label htmlFor="orderSens" style={{ fontSize: '0.85rem', color: 'var(--text-main)' }}>Require exact row ordering (ORDER BY sensitive)</label>
                </div>
              </>
            )}

            {qType === 'MCQ' && (
              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '8px', color: 'var(--text-muted)' }}>Options</label>
                {mcqOptions.map((opt, i) => (
                  <div key={i} style={{ display: 'flex', gap: '8px', marginBottom: '8px', alignItems: 'center' }}>
                    <input type="radio" name="mcqCorrect" checked={opt.isCorrect} onChange={() => setMcqOptions(mcqOptions.map((o, idx) => ({ ...o, isCorrect: idx === i })))} />
                    <input type="text" className="input-field" placeholder={`Option ${i+1}`} value={opt.optionText} onChange={e => {
                      const copy = [...mcqOptions]; copy[i].optionText = e.target.value; setMcqOptions(copy);
                    }} required />
                  </div>
                ))}
                <button type="button" className="btn btn-secondary" style={{ fontSize: '0.75rem', marginTop: '4px' }} onClick={() => setMcqOptions([...mcqOptions, { optionText: '', isCorrect: false }])}>
                  + Add Choice
                </button>
              </div>
            )}

            <button type="submit" className="btn btn-primary">Publish to Question Bank</button>
          </form>
        </Modal>
      </div>
    </div>
  );
};
