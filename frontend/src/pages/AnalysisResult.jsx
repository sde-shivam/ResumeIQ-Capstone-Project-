import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import ScoreRing from '../components/common/ScoreRing';
import './AnalysisResult.css';

const AnalysisResult = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    analysisAPI.getById(id)
      .then(res => setAnalysis(res.data))
      .catch(() => setError('Analysis not found or you do not have access.'))
      .finally(() => setLoading(false));
  }, [id]);

  const handleDownload = async () => {
    setDownloading(true);
    try {
      const res = await analysisAPI.downloadReport(id);
      const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = `ats-report-${id}.pdf`;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch { setError('Failed to download report. Please try again.'); }
    finally { setDownloading(false); }
  };

  const getScoreColor = s => s >= 70 ? 'var(--green-600)' : s >= 50 ? 'var(--amber-600)' : 'var(--red-600)';
  const getScoreBg = s => s >= 70 ? 'var(--green-50)' : s >= 50 ? 'var(--amber-50)' : 'var(--red-50)';
  const getScoreBorder = s => s >= 70 ? 'var(--green-100)' : s >= 50 ? 'var(--amber-100)' : 'var(--red-100)';
  const getScoreMessage = s => s >= 70 ? 'Strong match — your resume is well optimized for this role.' : s >= 50 ? 'Moderate match — apply the suggestions below to improve your score.' : 'Low match — significant resume optimization is recommended before applying.';

  if (loading) return (
    <div className="loading-screen">
      <div className="loading-inner">
        <span className="spinner spinner-dark spinner-lg" />
        <p>Loading analysis results...</p>
      </div>
    </div>
  );

  if (error) return (
    <div className="page-wrapper">
      <div className="container">
        <div className="alert alert-error">{error}</div>
        <Link to="/history" className="btn btn-secondary">Back to History</Link>
      </div>
    </div>
  );

  const score = analysis.atsScore || 0;

  return (
    <div className="page-wrapper">
      <div className="container">
        {/* Breadcrumb */}
        <div className="result-breadcrumb animate-fade-in">
          <button onClick={() => navigate(-1)} className="back-link">
            <ArrowLeftIcon /> Back
          </button>
          <span className="bc-sep">/</span>
          <span className="bc-current">Analysis #{analysis.id}</span>
        </div>

        {/* Header */}
        <div className="result-header animate-fade-in">
          <div className="result-header-info">
            <h1 className="page-title">{analysis.jobTitle || 'ATS Analysis Result'}</h1>
            <div className="result-meta">
              <span className="meta-chip"><FileIcon /> {analysis.resumeFileName}</span>
              {analysis.createdAt && (
                <span className="meta-chip"><CalIcon /> {new Date(analysis.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
              )}
            </div>
          </div>
          <button className="btn btn-secondary" onClick={handleDownload} disabled={downloading}>
            {downloading ? <><span className="spinner spinner-dark" style={{width:14,height:14,borderWidth:2}} /> Downloading...</> : <><DownloadIcon /> Download PDF</>}
          </button>
        </div>

        {/* Score Hero */}
        <div className="score-hero animate-scale-in" style={{ background: getScoreBg(score), border: `1px solid ${getScoreBorder(score)}` }}>
          <div className="score-hero-ring">
            <ScoreRing score={score} size={160} />
          </div>
          <div className="score-hero-details">
            <div className="score-hero-title" style={{ color: getScoreColor(score) }}>
              ATS Score: {Math.round(score)}/100
            </div>
            <p className="score-hero-msg">{getScoreMessage(score)}</p>
            <div className="score-progress-bar">
              <div className="score-progress-track">
                <div
                  className="score-progress-fill"
                  style={{ width: `${score}%`, background: getScoreColor(score), transition: 'width 1.2s cubic-bezier(0.4, 0, 0.2, 1)' }}
                />
              </div>
              <span style={{ color: getScoreColor(score), fontWeight: 700, fontSize: 14 }}>{Math.round(score)}%</span>
            </div>
          </div>
        </div>

        {/* Keywords */}
        <div className="two-col-grid animate-fade-in" style={{ animationDelay: '150ms' }}>
          <div className="card">
            <div className="section-title-row">
              <h3 className="section-title green">Matched Keywords</h3>
              <span className="count-pill green">{analysis.matchedKeywords?.length || 0}</span>
            </div>
            <div className="keyword-cloud">
              {analysis.matchedKeywords?.length > 0
                ? analysis.matchedKeywords.map((kw, i) => <span key={i} className="kw-tag matched">{kw}</span>)
                : <p className="no-items-msg">No matched keywords detected</p>
              }
            </div>
          </div>

          <div className="card">
            <div className="section-title-row">
              <h3 className="section-title red">Missing Keywords</h3>
              <span className="count-pill red">{analysis.missingKeywords?.length || 0}</span>
            </div>
            <div className="keyword-cloud">
              {analysis.missingKeywords?.length > 0
                ? analysis.missingKeywords.map((kw, i) => <span key={i} className="kw-tag missing">{kw}</span>)
                : <p className="no-items-msg">No missing keywords — great alignment!</p>
              }
            </div>
          </div>
        </div>

        {/* Strong & Weak Points */}
        {(analysis.strongPoints?.length > 0 || analysis.weakPoints?.length > 0) && (
          <div className="two-col-grid animate-fade-in" style={{ animationDelay: '200ms' }}>
            {analysis.strongPoints?.length > 0 && (
              <div className="card">
                <div className="section-title-row">
                  <h3 className="section-title green">Strong Points</h3>
                </div>
                <ul className="points-list">
                  {analysis.strongPoints.map((pt, i) => (
                    <li key={i} className="point-item">
                      <div className="point-icon green"><CheckIcon /></div>
                      <span>{pt}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
            {analysis.weakPoints?.length > 0 && (
              <div className="card">
                <div className="section-title-row">
                  <h3 className="section-title amber">Areas to Improve</h3>
                </div>
                <ul className="points-list">
                  {analysis.weakPoints.map((pt, i) => (
                    <li key={i} className="point-item">
                      <div className="point-icon amber"><WarnIcon /></div>
                      <span>{pt}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}

        {/* AI Suggestions */}
        {Boolean(analysis.aiSuggestions && analysis.aiSuggestions.trim().length > 0) && (
          <div className="card suggestions-card animate-fade-in" style={{ animationDelay: '250ms' }}>
            <div className="section-title-row">
              <h3 className="section-title blue">AI-Powered Suggestions</h3>
              <span className="ai-badge">Groq AI</span>
            </div>
            <div className="suggestions-grid">
              {analysis.aiSuggestions.split('\n')
                .map(s => s.replace(/^[•·\-\d.]\s*/, '').trim())
                .filter(s => s.length > 0)
                .map((suggestion, i) => (
                  <div className="suggestion-card" key={i} style={{ animationDelay: `${i * 50}ms` }}>
                    <div className="suggestion-num">{i + 1}</div>
                    <p>{suggestion}</p>
                  </div>
                ))}
            </div>
          </div>
        )}

        {/* Actions */}
        <div className="result-actions animate-fade-in" style={{ animationDelay: '300ms' }}>
          <Link to="/analyze" className="btn btn-primary btn-lg">Run New Analysis</Link>
          <Link to="/history" className="btn btn-secondary btn-lg">View All Analyses</Link>
          <button className="btn btn-secondary btn-lg" onClick={handleDownload} disabled={downloading}>
            {downloading ? 'Downloading...' : 'Download PDF Report'}
          </button>
        </div>
      </div>
    </div>
  );
};

const ArrowLeftIcon = () => <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M19 12H5M12 19l-7-7 7-7"/></svg>;
const FileIcon = () => <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>;
const CalIcon = () => <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>;
const DownloadIcon = () => <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4M7 10l5 5 5-5M12 15V3"/></svg>;
const CheckIcon = () => <svg width="11" height="11" viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd"/></svg>;
const WarnIcon = () => <svg width="11" height="11" viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd"/></svg>;

export default AnalysisResult;
