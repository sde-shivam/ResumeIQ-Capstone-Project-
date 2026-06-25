import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';

const Navbar = () => {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 8);
    window.addEventListener('scroll', onScroll);
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => setMobileOpen(false), [location.pathname]);

  const handleLogout = () => { logout(); navigate('/login'); };

  const isActive = path => location.pathname === path;

  const navLinks = [
    { path: '/dashboard', label: 'Dashboard' },
    { path: '/resumes', label: 'Resumes' },
    { path: '/analyze', label: 'Analyze' },
    { path: '/history', label: 'History' },
  ];

  return (
    <nav className={`navbar ${scrolled ? 'navbar-scrolled' : ''}`}>
      <div className="navbar-inner">
        <Link to="/" className="nav-brand">
          <div className="brand-logo">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5">
              <path d="M9 12h6M9 16h6M9 8h6M5 4h14a2 2 0 012 2v14a2 2 0 01-2 2H5a2 2 0 01-2-2V6a2 2 0 012-2z"/>
            </svg>
          </div>
          <span className="brand-name">ResumeIQ</span>
        </Link>

        {isAuthenticated && (
          <>
            <div className="nav-links">
              {navLinks.map(link => (
                <Link key={link.path} to={link.path} className={`nav-link ${isActive(link.path) ? 'active' : ''}`}>
                  {link.label}
                </Link>
              ))}
            </div>

            <div className="nav-right">
              <div className="nav-user">
                <div className="user-avatar">{user?.name?.charAt(0).toUpperCase()}</div>
                <span className="user-name">{user?.name}</span>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={handleLogout}>Sign Out</button>
            </div>

            <button className={`hamburger ${mobileOpen ? 'open' : ''}`} onClick={() => setMobileOpen(!mobileOpen)}>
              <span /><span /><span />
            </button>
          </>
        )}
      </div>

      {isAuthenticated && mobileOpen && (
        <div className="mobile-menu animate-slide-down">
          {navLinks.map(link => (
            <Link key={link.path} to={link.path} className={`mobile-link ${isActive(link.path) ? 'active' : ''}`}>
              {link.label}
            </Link>
          ))}
          <div className="mobile-divider" />
          <button className="mobile-logout" onClick={handleLogout}>Sign Out</button>
        </div>
      )}
    </nav>
  );
};

export default Navbar;
