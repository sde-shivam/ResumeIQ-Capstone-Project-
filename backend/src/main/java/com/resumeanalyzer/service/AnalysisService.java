package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.request.AnalysisRequest;
import com.resumeanalyzer.dto.response.AnalysisResponse;
import com.resumeanalyzer.dto.response.DashboardResponse;
import java.util.List;

public interface AnalysisService {
    AnalysisResponse analyzeResume(AnalysisRequest request, String userEmail);
    List<AnalysisResponse> getUserAnalyses(String userEmail);
    List<AnalysisResponse> getResumeAnalyses(Long resumeId, String userEmail);
    AnalysisResponse getAnalysisById(Long analysisId, String userEmail);
    DashboardResponse getDashboard(String userEmail);
    byte[] generatePdfReport(Long analysisId, String userEmail);
}
