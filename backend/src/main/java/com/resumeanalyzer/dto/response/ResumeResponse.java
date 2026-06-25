package com.resumeanalyzer.dto.response;

import java.time.LocalDateTime;

public class ResumeResponse {
    private Long id;
    private String fileName;
    private String extractedText;
    private LocalDateTime uploadedAt;
    private int analysisCount;

    public ResumeResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public int getAnalysisCount() { return analysisCount; }
    public void setAnalysisCount(int analysisCount) { this.analysisCount = analysisCount; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String fileName;
        private String extractedText;
        private LocalDateTime uploadedAt;
        private int analysisCount;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder fileName(String fileName) { this.fileName = fileName; return this; }
        public Builder extractedText(String extractedText) { this.extractedText = extractedText; return this; }
        public Builder uploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; return this; }
        public Builder analysisCount(int analysisCount) { this.analysisCount = analysisCount; return this; }

        public ResumeResponse build() {
            ResumeResponse r = new ResumeResponse();
            r.id = id; r.fileName = fileName; r.extractedText = extractedText;
            r.uploadedAt = uploadedAt; r.analysisCount = analysisCount;
            return r;
        }
    }
}
