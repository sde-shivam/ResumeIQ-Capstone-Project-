import React, { useEffect, useState } from 'react';
import './ScoreRing.css';

const ScoreRing = ({ score = 0, size = 140 }) => {
  const [animatedScore, setAnimatedScore] = useState(0);
  const strokeWidth = 10;
  const radius = (size / 2) - strokeWidth;
  const circumference = 2 * Math.PI * radius;

  useEffect(() => {
    let start = 0;
    const end = Math.round(score);
    if (start === end) return;
    const duration = 1200;
    const step = end / (duration / 16);
    const timer = setInterval(() => {
      start += step;
      if (start >= end) { setAnimatedScore(end); clearInterval(timer); }
      else setAnimatedScore(Math.round(start));
    }, 16);
    return () => clearInterval(timer);
  }, [score]);

  const offset = circumference - (animatedScore / 100) * circumference;

  const getColor = s => s >= 70 ? '#16a34a' : s >= 50 ? '#d97706' : '#dc2626';
  const getLabel = s => s >= 70 ? 'Excellent' : s >= 50 ? 'Average' : 'Weak';
  const getBg = s => s >= 70 ? '#f0fdf4' : s >= 50 ? '#fffbeb' : '#fef2f2';

  const color = getColor(score);
  const bg = getBg(score);

  return (
    <div className="score-ring" style={{ width: size, height: size }}>
      <div className="score-ring-bg" style={{ background: bg, borderRadius: '50%', width: size, height: size, position: 'absolute' }} />
      <svg width={size} height={size} style={{ position: 'absolute', top: 0, left: 0 }}>
        <circle cx={size/2} cy={size/2} r={radius} fill="none" stroke="#e2e8f0" strokeWidth={strokeWidth} />
        <circle
          cx={size/2} cy={size/2} r={radius}
          fill="none"
          stroke={color}
          strokeWidth={strokeWidth}
          strokeDasharray={circumference}
          strokeDashoffset={offset}
          strokeLinecap="round"
          transform={`rotate(-90 ${size/2} ${size/2})`}
          style={{ transition: 'stroke-dashoffset 0.05s linear', filter: `drop-shadow(0 0 6px ${color}40)` }}
        />
      </svg>
      <div className="score-ring-content">
        <span className="score-ring-number" style={{ color }}>{animatedScore}</span>
        <span className="score-ring-unit" style={{ color: '#94a3b8' }}>/100</span>
        <span className="score-ring-label" style={{ color }}>{getLabel(score)}</span>
      </div>
    </div>
  );
};

export default ScoreRing;
