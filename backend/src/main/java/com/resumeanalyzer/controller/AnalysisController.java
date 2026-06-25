package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.request.AnalysisRequest;
import com.resumeanalyzer.dto.response.AnalysisResponse;
import com.resumeanalyzer.dto.response.DashboardResponse;
import com.resumeanalyzer.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analyses")
@CrossOrigin(origins = "http://localhost:3000")
public class AnalysisController {

    @Autowired
    private AnalysisService analysisService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(
            @Valid @RequestBody AnalysisRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(analysisService.analyzeResume(request, userDetails.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<AnalysisResponse>> getUserAnalyses(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(analysisService.getUserAnalyses(userDetails.getUsername()));
    }

    @GetMapping("/resume/{resumeId}")
    public ResponseEntity<List<AnalysisResponse>> getResumeAnalyses(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(analysisService.getResumeAnalyses(resumeId, userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnalysisResponse> getAnalysisById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(analysisService.getAnalysisById(id, userDetails.getUsername()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(analysisService.getDashboard(userDetails.getUsername()));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        byte[] report = analysisService.generatePdfReport(id, userDetails.getUsername());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ats-report-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(report);
    }
}
