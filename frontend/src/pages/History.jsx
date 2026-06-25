import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import './History.css';

const History = () => {
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('all');

  useEffect(() => {
    analysisAPI.getAll()
      .then(res => setAnalyses(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const getScoreColor = s => s >= 70 ? 'var(--green-600)' : s >= 50 ? 'var(--amber-600)' : 'var(--red-600)';
  const getScoreBg = s => s >= 70 ? 'var(--green-50)' : s >= 50 ? 'var(--amber-50)' : 'var(--red-50)';
  const getScoreBorder = s => s >= 70 ? 'var(--green-100)' : s >= 50 ? 'var(--amber-100)' : 'var(--red-100)';
  const getScoreLabel = s => s >= 70 ? 'Strong' : s >= 50 ? 'Average' : 'Weak';

  const filtered = analyses.filter(a => {
    const q = search.toLowerCase();
    const matchSearch = !q || a.resumeFileName?.toLowerCase().includes(q) || a.jobTitle?.toLowerCase().includes(q);
    const matchFilter = filter === 'all' || (filter === 'strong' && a.atsScore >= 70) || (filter === 'average' && a.atsScore >= 50 && a.atsScore < 70) || (filter === 'weak' && a.atsScore < 50);
    return matchSearch && matchFilter;
  });

  const formatDate = d => d ? new Date(d).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '';

  return (
    <div className="page-wrapper">
      <div className="container">
        <div className="history-header">
          <div>
            <h1 className="page-title">Analysis History</h1>
            <p className="page-subtitle">{analyses.length} total analyses</p>
          </div>
          <Link to="/analyze" className="btn btn-primary">New Analysis</Link>
        </div>

        {analyses.length > 0 && (
          <div className="history-controls animate-fade-in">
            <div className="search-box">
              <SearchIcon />
              <input
                type="text"
                className="search-input"
                placeholder="Search by resume or job title..."
                value={search}
                onChange={e => setSearch(e.target.value)}
              />
              {search && <button className="search-clear" onClick={() => setSearch('')}><CloseIcon /></button>}
            </div>
            <div className="filter-tabs">
              {[['all', 'All'], ['strong', 'Strong (70+)'], ['average', 'Average (50-69)'], ['weak', 'Weak (<50)']].map(([val, label]) => (
                <button key={val} className={`filter-tab ${filter === val ? 'active' : ''}`} onClick={() => setFilter(val)}>
                  {label}
                </button>
              ))}
            </div>
          </div>
        )}

        {loading ? (
          <div className="history-skeleton">
            {[1,2,3,4].map(i => <div key={i} className="skeleton" style={{ height: 96, marginBottom: 10 }} />)}
          </div>
        ) : analyses.length === 0 ? (
          <div className="card empty-state animate-scale-in">
            <div className="empty-state-icon"><HistoryIcon /></div>
            <h3 className="empty-state-title">No analyses yet</h3>
            <p className="empty-state-desc">Run your first resume analysis to see detailed AI-powered feedback here</p>
            <Link to="/analyze" className="btn btn-primary btn-lg">Start Analyzing</Link>
          </div>
        ) : filtered.length === 0 ? (
          <div className="card empty-state animate-scale-in">
            <div className="empty-state-icon"><SearchIcon2 /></div>
            <h3 className="empty-state-title">No results found</h3>
            <p className="empty-state-desc">Try a different search term or filter</p>
            <button className="btn btn-secondary" onClick={() => { setSearch(''); setFilter('all'); }}>Clear Filters</button>
          </div>
        ) : (
          <div className="history-list">
            <div className="history-count">{filtered.length} result{filtered.length !== 1 ? 's' : ''}</div>
            {filtered.map((a, i) => (
              <Link to={`/analysis/${a.id}`} key={a.id} className="history-card animate-fade-in" style={{ animationDelay: `${i * 40}ms` }}>
                <div
                  className="history-score-block"
                  style={{ background: getScoreBg(a.atsScore), border: `1px solid ${getScoreBorder(a.atsScore)}` }}
                >
                  <div className="history-score-num" style={{ color: getScoreColor(a.atsScore) }}>{Math.round(a.atsScore)}</div>
                  <div className="history-score-label" style={{ color: getScoreColor(a.atsScore) }}>{getScoreLabel(a.atsScore)}</div>
                </div>
                <div className="history-info">
                  <div className="history-title">{a.jobTitle || 'Untitled Position'}</div>
                  <div className="history-resume"><FileIcon /> {a.resumeFileName}</div>
                  <div className="history-tags">
                    {a.matchedKeywords?.slice(0, 3).map((kw, j) => <span key={j} className="tag tag-green">{kw}</span>)}
                    {a.missingKeywords?.slice(0, 2).map((kw, j) => <span key={j} className="tag tag-red">{kw}</span>)}
                  </div>
                </div>
                <div className="history-right">
                  <div className="history-date">{formatDate(a.createdAt)}</div>
                  <div className="history-arrow"><ChevronIcon /></div>
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

const SearchIcon = () => <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="var(--slate-400)" strokeWidth="2" style={{flexShrink:0}}><circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/></svg>;
const SearchIcon2 = () => <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" strokeWidth="1.5"><circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/></svg>;
const CloseIcon = () => <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>;
const FileIcon = () => <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>;
const ChevronIcon = () => <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><polyline points="9 18 15 12 9 6"/></svg>;
const HistoryIcon = () => <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" strokeWidth="1.5"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>;

export default History;
