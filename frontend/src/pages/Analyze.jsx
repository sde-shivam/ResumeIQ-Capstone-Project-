import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { resumeAPI, analysisAPI } from '../services/api';
import './Analyze.css';

const Analyze = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const [resumes, setResumes] = useState([]);
  const [form, setForm] = useState({ resumeId: location.state?.resumeId || '', jobTitle: '', jobDescription: '' });
  const [loading, setLoading] = useState(false);
  const [fetchingResumes, setFetchingResumes] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    resumeAPI.getAll()
      .then(res => setResumes(res.data))
      .catch(() => setError('Failed to load resumes'))
      .finally(() => setFetchingResumes(false));
  }, []);

  const handleChange = e => { setForm({ ...form, [e.target.name]: e.target.value }); setError(''); };

  const handleSubmit = async e => {
    e.preventDefault();
    if (!form.resumeId) { setError('Please select a resume to analyze'); return; }
    if (!form.jobDescription.trim()) { setError('Please paste the job description'); return; }
    if (form.jobDescription.trim().length < 50) { setError('Job description is too short — paste the full description for accurate results'); return; }
    setLoading(true); setError('');
    try {
      const res = await analysisAPI.analyze({ resumeId: parseInt(form.resumeId), jobTitle: form.jobTitle, jobDescription: form.jobDescription });
      navigate(`/analysis/${res.data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Analysis failed. Please try again.');
      setLoading(false);
    }
  };

  const selectedResume = resumes.find(r => r.id === parseInt(form.resumeId));

  return (
    <div className="page-wrapper">
      <div className="container">
        <div className="page-header">
          <h1 className="page-title">New Analysis</h1>
          <p className="page-subtitle">Select your resume and paste a job description to receive AI-powered ATS feedback</p>
        </div>

        {error && <div className="alert alert-error" style={{marginBottom:20}}><AlertIcon /> {error}</div>}

        <div className="analyze-layout">
          <form onSubmit={handleSubmit} className="analyze-form">
            <div className="card form-block animate-fade-in">
              <div className="form-block-title">
                <div className="step-number">1</div>
                <span>Select Resume</span>
              </div>

              {fetchingResumes ? (
                <div className="resumes-skeleton">
                  {[1,2].map(i => <div key={i} className="skeleton" style={{height:60,marginBottom:8}} />)}
                </div>
              ) : resumes.length === 0 ? (
                <div className="no-resumes-msg">
                  <p>No resumes uploaded yet.</p>
                  <button type="button" className="btn btn-primary btn-sm" onClick={() => navigate('/resumes')}>Upload Resume</button>
                </div>
              ) : (
                <div className="resume-radio-group">
                  {resumes.map(r => (
                    <label key={r.id} className={`resume-radio ${parseInt(form.resumeId) === r.id ? 'selected' : ''}`}>
                      <input type="radio" name="resumeId" value={r.id} checked={parseInt(form.resumeId) === r.id} onChange={handleChange} />
                      <div className="rr-file-icon"><FileIcon /></div>
                      <div className="rr-info">
                        <div className="rr-name">{r.fileName}</div>
                        <div className="rr-meta">{r.analysisCount} analyses</div>
                      </div>
                      {parseInt(form.resumeId) === r.id && <div className="rr-check"><CheckIcon /></div>}
                    </label>
                  ))}
                </div>
              )}
            </div>

            <div className="card form-block animate-fade-in" style={{ animationDelay: '100ms' }}>
              <div className="form-block-title">
                <div className="step-number">2</div>
                <span>Job Details</span>
              </div>
              <div className="form-group">
                <label className="form-label">Job Title <span className="label-optional">Optional</span></label>
                <input type="text" name="jobTitle" className="form-control" placeholder="e.g. Senior Java Developer" value={form.jobTitle} onChange={handleChange} />
              </div>
              <div className="form-group" style={{marginBottom:0}}>
                <label className="form-label">
                  Job Description
                  <span className="char-counter">{form.jobDescription.length} characters</span>
                </label>
                <textarea name="jobDescription" className="form-control jd-input" placeholder="Paste the complete job description here including requirements, responsibilities, and preferred qualifications..." value={form.jobDescription} onChange={handleChange} rows={12} required />
              </div>
            </div>

            <button type="submit" className="btn btn-primary btn-xl submit-analyze" disabled={loading || fetchingResumes || resumes.length === 0}>
              {loading ? (
                <><span className="spinner" /> Analyzing with Groq AI...</>
              ) : (
                <><SparkleIcon /> Run AI Analysis</>
              )}
            </button>

            {loading && (
              <div className="analyzing-notice animate-fade-in">
                <div className="analyzing-dot" /><div className="analyzing-dot" style={{animationDelay:'0.2s'}} /><div className="analyzing-dot" style={{animationDelay:'0.4s'}} />
                <span>Groq AI is analyzing your resume against the job description. This may take 15-30 seconds...</span>
              </div>
            )}
          </form>

          <div className="analyze-sidebar">
            <div className="card animate-fade-in" style={{ animationDelay: '200ms' }}>
              <h4 className="sidebar-title">What you will receive</h4>
              <div className="result-features">
                {[
                  ['ATS Compatibility Score', 'A score from 0-100 showing how well your resume matches the job'],
                  ['Matched Keywords', 'Skills and terms present in both your resume and the job description'],
                  ['Missing Keywords', 'Important keywords from the JD that are absent in your resume'],
                  ['Strong Points', 'What your resume does well for this role'],
                  ['Improvement Areas', 'Specific weaknesses to address'],
                  ['AI Suggestions', '5-7 concrete steps to improve your resume'],
                  ['PDF Report', 'Downloadable full analysis report'],
                ].map(([title, desc]) => (
                  <div className="result-feature" key={title}>
                    <div className="rf-dot" />
                    <div>
                      <div className="rf-title">{title}</div>
                      <div className="rf-desc">{desc}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {selectedResume && (
              <div className="card selected-resume-card animate-scale-in">
                <div className="src-label">Selected Resume</div>
                <div className="src-name"><FileIcon /> {selectedResume.fileName}</div>
                {selectedResume.extractedText && (
                  <div className="src-preview">
                    <div className="src-preview-label">Extracted text preview</div>
                    <p>{selectedResume.extractedText.substring(0, 180)}...</p>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

const FileIcon = () => <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#3b82f6" strokeWidth="2"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>;
const CheckIcon = () => <svg width="16" height="16" viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd"/></svg>;
const SparkleIcon = () => <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 2l2.4 7.4H22l-6.2 4.5 2.4 7.4L12 17l-6.2 4.3 2.4-7.4L2 9.4h7.6z"/></svg>;
const AlertIcon = () => <svg width="16" height="16" viewBox="0 0 20 20" fill="currentColor" style={{flexShrink:0}}><path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd"/></svg>;

export default Analyze;
