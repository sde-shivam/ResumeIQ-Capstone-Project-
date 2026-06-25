# AI Resume Analyzer & ATS Optimizer
 Spring Boot + React + Gemini AI + JWT.

---

## Quick Setup (2 steps)

### Step 1 — Run Backend
```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```
Backend starts at: http://localhost:8080
MySQL database is created automatically.

### Step 2 — Run Frontend
Open a NEW terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend starts at: http://localhost:3000

---

## Tech Stack
- Backend: Spring Boot 3.3.5, Spring Security, JWT, JPA
- AI: Google Gemini 1.5 Flash (REST API)
- Database: MySQL 8
- PDF: Apache PDFBox 3.0 (extract), iText 5 (generate report)
- Frontend: React 18, Vite, React Router v6, Recharts, React Dropzone

## Features
- JWT Authentication (Register / Login)
- Resume Upload (PDF & DOCX)
- AI-Powered ATS Analysis via Gemini
- ATS Score with animated ring
- Matched & Missing Keywords
- Strong Points & Weak Points
- AI Improvement Suggestions
- Dashboard with charts
- Analysis History with search & filter
- PDF Report Download

## Requirements
- Java 21
- Maven 3.8+
- Node.js 18+
- MySQL 8+
