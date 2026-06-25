package com.resumeanalyzer.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AnalysisResponse {
    private Long id;
    private Long resumeId;
    private String resumeFileName;
    private String jobTitle;
    private String jobDescription;
    private Double atsScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private String aiSuggestions;
    private List<String> strongPoints;
    private List<String> weakPoints;
    private LocalDateTime createdAt;

    public AnalysisResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getResumeId() { return resumeId; }
    public void setResumeId(Long resumeId) { this.resumeId = resumeId; }

    public String getResumeFileName() { return resumeFileName; }
    public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public Double getAtsScore() { return atsScore; }
    public void setAtsScore(Double atsScore) { this.atsScore = atsScore; }

    public List<String> getMatchedKeywords() { return matchedKeywords; }
    public void setMatchedKeywords(List<String> matchedKeywords) { this.matchedKeywords = matchedKeywords; }

    public List<String> getMissingKeywords() { return missingKeywords; }
    public void setMissingKeywords(List<String> missingKeywords) { this.missingKeywords = missingKeywords; }

    public String getAiSuggestions() { return aiSuggestions; }
    public void setAiSuggestions(String aiSuggestions) { this.aiSuggestions = aiSuggestions; }

    public List<String> getStrongPoints() { return strongPoints; }
    public void setStrongPoints(List<String> strongPoints) { this.strongPoints = strongPoints; }

    public List<String> getWeakPoints() { return weakPoints; }
    public void setWeakPoints(List<String> weakPoints) { this.weakPoints = weakPoints; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Long resumeId;
        private String resumeFileName;
        private String jobTitle;
        private String jobDescription;
        private Double atsScore;
        private List<String> matchedKeywords;
        private List<String> missingKeywords;
        private String aiSuggestions;
        private List<String> strongPoints;
        private List<String> weakPoints;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder resumeId(Long resumeId) { this.resumeId = resumeId; return this; }
        public Builder resumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; return this; }
        public Builder jobTitle(String jobTitle) { this.jobTitle = jobTitle; return this; }
        public Builder jobDescription(String jobDescription) { this.jobDescription = jobDescription; return this; }
        public Builder atsScore(Double atsScore) { this.atsScore = atsScore; return this; }
        public Builder matchedKeywords(List<String> matchedKeywords) { this.matchedKeywords = matchedKeywords; return this; }
        public Builder missingKeywords(List<String> missingKeywords) { this.missingKeywords = missingKeywords; return this; }
        public Builder aiSuggestions(String aiSuggestions) { this.aiSuggestions = aiSuggestions; return this; }
        public Builder strongPoints(List<String> strongPoints) { this.strongPoints = strongPoints; return this; }
        public Builder weakPoints(List<String> weakPoints) { this.weakPoints = weakPoints; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public AnalysisResponse build() {
            AnalysisResponse a = new AnalysisResponse();
            a.id = id; a.resumeId = resumeId; a.resumeFileName = resumeFileName;
            a.jobTitle = jobTitle; a.jobDescription = jobDescription; a.atsScore = atsScore;
            a.matchedKeywords = matchedKeywords; a.missingKeywords = missingKeywords;
            a.aiSuggestions = aiSuggestions; a.strongPoints = strongPoints;
            a.weakPoints = weakPoints; a.createdAt = createdAt;
            return a;
        }
    }
}
