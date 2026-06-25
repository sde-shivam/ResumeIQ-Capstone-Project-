import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDropzone } from 'react-dropzone';
import { resumeAPI } from '../services/api';
import './Resumes.css';

const Resumes = () => {
  const [resumes, setResumes] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const navigate = useNavigate();

  const fetchResumes = () => {
    resumeAPI.getAll()
      .then(res => setResumes(res.data))
      .catch(() => setError('Failed to load resumes'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchResumes(); }, []);
  useEffect(() => { if (success) { const t = setTimeout(() => setSuccess(''), 4000); return () => clearTimeout(t); } }, [success]);

  const onDrop = useCallback(async (accepted, rejected) => {
    if (rejected.length > 0) { setError('Only PDF and DOCX files are supported'); return; }
    if (!accepted.length) return;
    const file = accepted[0];
    setUploading(true); setError(''); setSuccess('');
    const fd = new FormData();
    fd.append('file', file);
    try {
      await resumeAPI.upload(fd);
      setSuccess(`"${file.name}" uploaded and processed successfully.`);
      fetchResumes();
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally { setUploading(false); }
  }, []);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: { 'application/pdf': ['.pdf'], 'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['.docx'] },
    multiple: false,
    disabled: uploading,
  });

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Delete "${name}"? All associated analyses will also be removed.`)) return;
    try {
      await resumeAPI.delete(id);
      setResumes(resumes.filter(r => r.id !== id));
      setSuccess('Resume deleted successfully.');
    } catch { setError('Failed to delete resume.'); }
  };

  const formatDate = d => d ? new Date(d).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '';
  const formatSize = text => text ? `${Math.round(text.length / 1000)}k chars extracted` : '';

  return (
    <div className="page-wrapper">
      <div className="container">
        <div className="page-header">
          <h1 className="page-title">Resumes</h1>
          <p className="page-subtitle">Upload and manage your resume files</p>
        </div>

        {error && <div className="alert alert-error"><AlertIcon /> {error}</div>}
        {success && <div className="alert alert-success"><CheckIcon /> {success}</div>}

        <div className="card upload-zone-card animate-fade-in">
          <div {...getRootProps()} className={`upload-zone ${isDragActive ? 'drag-over' : ''} ${uploading ? 'uploading' : ''}`}>
            <input {...getInputProps()} />
            {uploading ? (
              <div className="upload-state">
                <div className="upload-spinner"><span className="spinner spinner-dark" style={{width:28,height:28,borderWidth:3}} /></div>
                <p className="upload-title">Processing your resume...</p>
                <p className="upload-sub">Extracting text and preparing for analysis</p>
              </div>
            ) : isDragActive ? (
              <div className="upload-state">
                <div className="upload-icon-ring active"><UploadIcon /></div>
                <p className="upload-title">Release to upload</p>
              </div>
            ) : (
              <div className="upload-state">
                <div className="upload-icon-ring"><UploadIcon /></div>
                <p className="upload-title">Drag and drop your resume here</p>
                <p className="upload-sub">or click to browse from your computer</p>
                <div className="upload-formats"><span>PDF</span><span>DOCX</span><span>Max 10MB</span></div>
              </div>
            )}
          </div>
        </div>

        {loading ? (
          <div className="resumes-loading">
            {[1,2,3].map(i => <div key={i} className="skeleton" style={{height:88,marginBottom:12}} />)}
          </div>
        ) : resumes.length === 0 ? (
          <div className="card empty-state animate-scale-in">
            <div className="empty-state-icon"><DocIcon /></div>
            <h3 className="empty-state-title">No resumes uploaded yet</h3>
            <p className="empty-state-desc">Upload your resume above to start analyzing it against job descriptions</p>
          </div>
        ) : (
          <div>
            <div className="section-label">{resumes.length} resume{resumes.length !== 1 ? 's' : ''}</div>
            <div className="resumes-list">
              {resumes.map((resume, i) => (
                <div className="resume-row card animate-fade-in" key={resume.id} style={{ animationDelay: `${i * 60}ms` }}>
                  <div className="resume-row-icon"><FileIcon /></div>
                  <div className="resume-row-info">
                    <div className="resume-row-name">{resume.fileName}</div>
                    <div className="resume-row-meta">
                      <span>Uploaded {formatDate(resume.uploadedAt)}</span>
                      {resume.extractedText && <span className="meta-sep">·</span>}
                      {resume.extractedText && <span>{formatSize(resume.extractedText)}</span>}
                      {resume.analysisCount > 0 && <><span className="meta-sep">·</span><span>{resume.analysisCount} analysis{resume.analysisCount !== 1 ? 'es' : ''}</span></>}
                    </div>
                  </div>
                  <div className="resume-row-actions">
                    <button className="btn btn-primary btn-sm" onClick={() => navigate('/analyze', { state: { resumeId: resume.id, resumeFileName: resume.fileName } })}>
                      Analyze
                    </button>
                    <button className="btn btn-secondary btn-sm" onClick={() => handleDelete(resume.id, resume.fileName)}>
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

const UploadIcon = () => <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4M17 8l-5-5-5 5M12 3v12"/></svg>;
const DocIcon = () => <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" strokeWidth="1.5"><path d="M9 12h6M9 16h6M9 8h6M5 4h14a2 2 0 012 2v14a2 2 0 01-2 2H5a2 2 0 01-2-2V6a2 2 0 012-2z"/></svg>;
const FileIcon = () => <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#3b82f6" strokeWidth="2"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>;
const AlertIcon = () => <svg width="16" height="16" viewBox="0 0 20 20" fill="currentColor" style={{flexShrink:0}}><path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd"/></svg>;
const CheckIcon = () => <svg width="16" height="16" viewBox="0 0 20 20" fill="currentColor" style={{flexShrink:0}}><path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd"/></svg>;

export default Resumes;
