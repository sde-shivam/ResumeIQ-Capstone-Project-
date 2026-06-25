import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import ScoreRing from '../components/common/ScoreRing';
import './Dashboard.css';

const StatCard = ({ label, value, sub, icon, color, delay }) => (
  <div className="stat-card animate-fade-in" style={{ animationDelay: `${delay}ms` }}>
    <div className="stat-card-icon" style={{ background: color }}>{icon}</div>
    <div className="stat-card-body">
      <div className="stat-card-value">{value}</div>
      <div className="stat-card-label">{label}</div>
      {sub && <div className="stat-card-sub">{sub}</div>}
    </div>
  </div>
);

const CustomTooltip = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="chart-tooltip">
      <div className="tooltip-label">{label}</div>
      <div className="tooltip-value">{payload[0].value}%</div>
    </div>
  );
};

const Dashboard = () => {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    analysisAPI.getDashboard()
      .then(res => setData(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return (
    <div className="loading-screen">
      <div className="loading-inner">
        <span className="spinner spinner-dark spinner-lg" />
        <p>Loading your dashboard...</p>
      </div>
    </div>
  );

  const chartData = data?.recentAnalyses?.slice(0, 6).reverse().map((a, i) => ({
    name: a.resumeFileName?.replace(/\.[^.]+$/, '').substring(0, 10) || `#${i+1}`,
    score: Math.round(a.atsScore || 0),
  })) || [];

  const getScoreColor = s => s >= 70 ? 'var(--green-500)' : s >= 50 ? 'var(--amber-500)' : 'var(--red-500)';

  return (
    <div className="page-wrapper">
      <div className="container">
        <div className="dashboard-greeting animate-fade-in">
          <div>
            <h1 className="page-title">Good day, {user?.name?.split(' ')[0]}</h1>
            <p className="page-subtitle">Here is your resume performance overview</p>
          </div>
          <Link to="/analyze" className="btn btn-primary">New Analysis</Link>
        </div>

        <div className="stats-row">
          <StatCard label="Resumes Uploaded" value={data?.totalResumes || 0} icon={<DocIcon />} color="#eff6ff" delay={0} />
          <StatCard label="Total Analyses" value={data?.totalAnalyses || 0} icon={<SearchIcon />} color="#f0fdf4" delay={80} />
          <StatCard label="Average ATS Score" value={`${data?.averageAtsScore?.toFixed(1) || '0.0'}%`} icon={<ChartIcon />} color="#fffbeb" delay={160} />
          <StatCard label="AI Engine" value="Groq" sub="llama-3.3-70b" icon={<AIIcon />} color="#fdf4ff" delay={240} />
        </div>

        <div className="dashboard-grid">
          {chartData.length > 0 && (
            <div className="card animate-fade-in" style={{ animationDelay: '200ms' }}>
              <div className="card-header-row">
                <h3 className="card-title">ATS Score Trend</h3>
                <Link to="/history" className="btn btn-ghost btn-sm">View All</Link>
              </div>
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={chartData} margin={{ top: 4, right: 4, bottom: 0, left: -20 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" vertical={false} />
                  <XAxis dataKey="name" tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                  <YAxis domain={[0, 100]} tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                  <Tooltip content={<CustomTooltip />} cursor={{ fill: 'rgba(59,130,246,0.05)' }} />
                  <Bar dataKey="score" fill="#3b82f6" radius={[6, 6, 0, 0]} maxBarSize={48} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}

          {data?.averageAtsScore > 0 && (
            <div className="card score-overview animate-fade-in" style={{ animationDelay: '300ms' }}>
              <h3 className="card-title">Overall Performance</h3>
              <div className="score-center">
                <ScoreRing score={data.averageAtsScore} size={160} />
                <p className="score-center-desc">Average ATS compatibility across all analyses</p>
              </div>
            </div>
          )}
        </div>

        {data?.recentAnalyses?.length > 0 && (
          <div className="card animate-fade-in" style={{ animationDelay: '350ms' }}>
            <div className="card-header-row">
              <h3 className="card-title">Recent Analyses</h3>
              <Link to="/history" className="btn btn-ghost btn-sm">View All</Link>
            </div>
            <div className="analysis-table">
              <div className="table-header">
                <span>Resume</span>
                <span>Position</span>
                <span>Score</span>
                <span>Date</span>
                <span></span>
              </div>
              {data.recentAnalyses.map((a, i) => (
                <div className="table-row" key={a.id} style={{ animationDelay: `${i * 60}ms` }}>
                  <span className="tr-resume">{a.resumeFileName}</span>
                  <span className="tr-job">{a.jobTitle || '—'}</span>
                  <span className="tr-score" style={{ color: getScoreColor(a.atsScore) }}>{Math.round(a.atsScore)}%</span>
                  <span className="tr-date">{new Date(a.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}</span>
                  <Link to={`/analysis/${a.id}`} className="btn btn-ghost btn-sm">View</Link>
                </div>
              ))}
            </div>
          </div>
        )}

        {(!data?.totalAnalyses || data.totalAnalyses === 0) && (
          <div className="card empty-state animate-scale-in">
            <div className="empty-state-icon"><DocIcon /></div>
            <h3 className="empty-state-title">No analyses yet</h3>
            <p className="empty-state-desc">Upload your resume and paste a job description to get your first AI-powered ATS score and improvement suggestions.</p>
            <Link to="/resumes" className="btn btn-primary btn-lg">Get Started</Link>
          </div>
        )}
      </div>
    </div>
  );
};

const DocIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#3b82f6" strokeWidth="2">
    <path d="M9 12h6M9 16h6M9 8h6M5 4h14a2 2 0 012 2v14a2 2 0 01-2 2H5a2 2 0 01-2-2V6a2 2 0 012-2z"/>
  </svg>
);
const SearchIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#16a34a" strokeWidth="2">
    <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
  </svg>
);
const ChartIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#d97706" strokeWidth="2">
    <path d="M18 20V10M12 20V4M6 20v-6"/>
  </svg>
);
const AIIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#9333ea" strokeWidth="2">
    <path d="M12 2a2 2 0 012 2c0 .74-.4 1.39-1 1.73V7h1a7 7 0 017 7h1a1 1 0 010 2h-1v1a2 2 0 01-2 2H5a2 2 0 01-2-2v-1H2a1 1 0 010-2h1a7 7 0 017-7h1V5.73A2 2 0 0110 4a2 2 0 012-2z"/>
  </svg>
);

export default Dashboard;
