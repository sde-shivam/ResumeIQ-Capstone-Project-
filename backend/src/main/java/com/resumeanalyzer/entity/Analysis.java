package com.resumeanalyzer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analyses")
public class Analysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(name = "job_description", columnDefinition = "LONGTEXT", nullable = false)
    private String jobDescription;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "ats_score")
    private Double atsScore;

    @Column(name = "matched_keywords", columnDefinition = "TEXT")
    private String matchedKeywords;

    @Column(name = "missing_keywords", columnDefinition = "TEXT")
    private String missingKeywords;

    @Column(name = "ai_suggestions", columnDefinition = "LONGTEXT")
    private String aiSuggestions;

    @Column(name = "strong_points", columnDefinition = "TEXT")
    private String strongPoints;

    @Column(name = "weak_points", columnDefinition = "TEXT")
    private String weakPoints;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Analysis() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public Double getAtsScore() { return atsScore; }
    public void setAtsScore(Double atsScore) { this.atsScore = atsScore; }

    public String getMatchedKeywords() { return matchedKeywords; }
    public void setMatchedKeywords(String matchedKeywords) { this.matchedKeywords = matchedKeywords; }

    public String getMissingKeywords() { return missingKeywords; }
    public void setMissingKeywords(String missingKeywords) { this.missingKeywords = missingKeywords; }

    public String getAiSuggestions() { return aiSuggestions; }
    public void setAiSuggestions(String aiSuggestions) { this.aiSuggestions = aiSuggestions; }

    public String getStrongPoints() { return strongPoints; }
    public void setStrongPoints(String strongPoints) { this.strongPoints = strongPoints; }

    public String getWeakPoints() { return weakPoints; }
    public void setWeakPoints(String weakPoints) { this.weakPoints = weakPoints; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Resume resume;
        private String jobDescription;
        private String jobTitle;
        private Double atsScore;
        private String matchedKeywords;
        private String missingKeywords;
        private String aiSuggestions;
        private String strongPoints;
        private String weakPoints;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder resume(Resume resume) { this.resume = resume; return this; }
        public Builder jobDescription(String jobDescription) { this.jobDescription = jobDescription; return this; }
        public Builder jobTitle(String jobTitle) { this.jobTitle = jobTitle; return this; }
        public Builder atsScore(Double atsScore) { this.atsScore = atsScore; return this; }
        public Builder matchedKeywords(String matchedKeywords) { this.matchedKeywords = matchedKeywords; return this; }
        public Builder missingKeywords(String missingKeywords) { this.missingKeywords = missingKeywords; return this; }
        public Builder aiSuggestions(String aiSuggestions) { this.aiSuggestions = aiSuggestions; return this; }
        public Builder strongPoints(String strongPoints) { this.strongPoints = strongPoints; return this; }
        public Builder weakPoints(String weakPoints) { this.weakPoints = weakPoints; return this; }

        public Analysis build() {
            Analysis a = new Analysis();
            a.id = id; a.resume = resume; a.jobDescription = jobDescription;
            a.jobTitle = jobTitle; a.atsScore = atsScore;
            a.matchedKeywords = matchedKeywords; a.missingKeywords = missingKeywords;
            a.aiSuggestions = aiSuggestions; a.strongPoints = strongPoints;
            a.weakPoints = weakPoints;
            return a;
        }
    }
}
