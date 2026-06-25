package com.resumeanalyzer.dto.response;

import java.util.List;

public class DashboardResponse {
    private long totalResumes;
    private long totalAnalyses;
    private double averageAtsScore;
    private List<AnalysisResponse> recentAnalyses;
    private List<ResumeResponse> recentResumes;

    public DashboardResponse() {}

    public long getTotalResumes() { return totalResumes; }
    public void setTotalResumes(long totalResumes) { this.totalResumes = totalResumes; }

    public long getTotalAnalyses() { return totalAnalyses; }
    public void setTotalAnalyses(long totalAnalyses) { this.totalAnalyses = totalAnalyses; }

    public double getAverageAtsScore() { return averageAtsScore; }
    public void setAverageAtsScore(double averageAtsScore) { this.averageAtsScore = averageAtsScore; }

    public List<AnalysisResponse> getRecentAnalyses() { return recentAnalyses; }
    public void setRecentAnalyses(List<AnalysisResponse> recentAnalyses) { this.recentAnalyses = recentAnalyses; }

    public List<ResumeResponse> getRecentResumes() { return recentResumes; }
    public void setRecentResumes(List<ResumeResponse> recentResumes) { this.recentResumes = recentResumes; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private long totalResumes;
        private long totalAnalyses;
        private double averageAtsScore;
        private List<AnalysisResponse> recentAnalyses;
        private List<ResumeResponse> recentResumes;

        public Builder totalResumes(long totalResumes) { this.totalResumes = totalResumes; return this; }
        public Builder totalAnalyses(long totalAnalyses) { this.totalAnalyses = totalAnalyses; return this; }
        public Builder averageAtsScore(double averageAtsScore) { this.averageAtsScore = averageAtsScore; return this; }
        public Builder recentAnalyses(List<AnalysisResponse> recentAnalyses) { this.recentAnalyses = recentAnalyses; return this; }
        public Builder recentResumes(List<ResumeResponse> recentResumes) { this.recentResumes = recentResumes; return this; }

        public DashboardResponse build() {
            DashboardResponse d = new DashboardResponse();
            d.totalResumes = totalResumes; d.totalAnalyses = totalAnalyses;
            d.averageAtsScore = averageAtsScore; d.recentAnalyses = recentAnalyses;
            d.recentResumes = recentResumes;
            return d;
        }
    }
}
