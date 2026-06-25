package com.resumeanalyzer.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.resumeanalyzer.dto.request.AnalysisRequest;
import com.resumeanalyzer.dto.response.AnalysisResponse;
import com.resumeanalyzer.dto.response.DashboardResponse;
import com.resumeanalyzer.dto.response.ResumeResponse;
import com.resumeanalyzer.entity.Analysis;
import com.resumeanalyzer.entity.Resume;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.BadRequestException;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.repository.AnalysisRepository;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.service.AnalysisService;
import com.resumeanalyzer.service.GroqAIService;
import com.resumeanalyzer.service.KeywordMatcherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalysisServiceImpl implements AnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisServiceImpl.class);

    @Autowired
    private AnalysisRepository analysisRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroqAIService groqAIService;

    @Autowired
    private KeywordMatcherService keywordMatcherService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public AnalysisResponse analyzeResume(AnalysisRequest request, String userEmail) {
        Resume resume = resumeRepository.findById(request.getResumeId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }

        String resumeText = resume.getExtractedText();
        String jdText = request.getJobDescription();

        // Step 1: Baseline keyword matching
        List<String> matched = keywordMatcherService.findMatchedKeywords(resumeText, jdText);
        List<String> missing = keywordMatcherService.findMissingKeywords(resumeText, jdText);
        double atsScore = keywordMatcherService.calculateBasicAtsScore(matched, missing);

        // Step 2: Groq AI Analysis (llama-3.3-70b-versatile)
        String aiResponseJson = groqAIService.analyzeResumeWithJD(resumeText, jdText, request.getJobTitle());

        List<String> aiSuggestions = new ArrayList<>();
        List<String> strongPoints = new ArrayList<>();
        List<String> weakPoints = new ArrayList<>();
        String overallFeedback = "";

        try {
            JsonNode aiJson = objectMapper.readTree(aiResponseJson);

            if (aiJson.has("atsScore") && !aiJson.get("atsScore").isNull()) {
                atsScore = aiJson.get("atsScore").asDouble();
            }
            if (aiJson.has("matchedKeywords") && aiJson.get("matchedKeywords").isArray()) {
                matched = new ArrayList<>();
                for (JsonNode node : aiJson.get("matchedKeywords")) matched.add(node.asText());
            }
            if (aiJson.has("missingKeywords") && aiJson.get("missingKeywords").isArray()) {
                missing = new ArrayList<>();
                for (JsonNode node : aiJson.get("missingKeywords")) missing.add(node.asText());
            }
            if (aiJson.has("suggestions") && aiJson.get("suggestions").isArray()) {
                for (JsonNode node : aiJson.get("suggestions")) aiSuggestions.add(node.asText());
            }
            if (aiJson.has("strongPoints") && aiJson.get("strongPoints").isArray()) {
                for (JsonNode node : aiJson.get("strongPoints")) strongPoints.add(node.asText());
            }
            if (aiJson.has("weakPoints") && aiJson.get("weakPoints").isArray()) {
                for (JsonNode node : aiJson.get("weakPoints")) weakPoints.add(node.asText());
            }
            if (aiJson.has("overallFeedback")) {
                overallFeedback = aiJson.get("overallFeedback").asText();
            }
        } catch (Exception e) {
            logger.error("Failed to parse AI response: {}", e.getMessage());
        }

        String suggestionsStr = String.join("||", aiSuggestions);
        if (!overallFeedback.isEmpty()) {
            suggestionsStr += "||FEEDBACK:" + overallFeedback;
        }

        Analysis analysis = Analysis.builder()
                .resume(resume)
                .jobDescription(jdText)
                .jobTitle(request.getJobTitle())
                .atsScore(atsScore)
                .matchedKeywords(String.join(",", matched))
                .missingKeywords(String.join(",", missing))
                .aiSuggestions(suggestionsStr)
                .strongPoints(String.join("||", strongPoints))
                .weakPoints(String.join("||", weakPoints))
                .build();

        analysis = analysisRepository.save(analysis);
        logger.info("Analysis saved id={} atsScore={}", analysis.getId(), atsScore);

        return toAnalysisResponse(analysis);
    }

    @Override
    public List<AnalysisResponse> getUserAnalyses(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return analysisRepository.findByResumeUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toAnalysisResponse).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisResponse> getResumeAnalyses(Long resumeId, String userEmail) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (!resume.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }
        return analysisRepository.findByResumeIdOrderByCreatedAtDesc(resumeId)
                .stream().map(this::toAnalysisResponse).collect(Collectors.toList());
    }

    @Override
    public AnalysisResponse getAnalysisById(Long analysisId, String userEmail) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));
        if (!analysis.getResume().getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }
        return toAnalysisResponse(analysis);
    }

    @Override
    public DashboardResponse getDashboard(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long userId = user.getId();

        long totalResumes = resumeRepository.countByUserId(userId);
        long totalAnalyses = analysisRepository.countByUserId(userId);
        double avgScore = analysisRepository.avgAtsScoreByUserId(userId).orElse(0.0);

        List<AnalysisResponse> recentAnalyses = analysisRepository
                .findRecentByUserId(userId, PageRequest.of(0, 5))
                .stream().map(this::toAnalysisResponse).collect(Collectors.toList());

        List<ResumeResponse> recentResumes = resumeRepository
                .findByUserIdOrderByUploadedAtDesc(userId).stream().limit(5)
                .map(r -> {
                    ResumeResponse rr = new ResumeResponse();
                    rr.setId(r.getId());
                    rr.setFileName(r.getFileName());
                    rr.setUploadedAt(r.getUploadedAt());
                    rr.setAnalysisCount(r.getAnalyses() != null ? r.getAnalyses().size() : 0);
                    return rr;
                }).collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalResumes(totalResumes)
                .totalAnalyses(totalAnalyses)
                .averageAtsScore(Math.round(avgScore * 10.0) / 10.0)
                .recentAnalyses(recentAnalyses)
                .recentResumes(recentResumes)
                .build();
    }

    @Override
    public byte[] generatePdfReport(Long analysisId, String userEmail) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        if (!analysis.getResume().getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }

        AnalysisResponse ar = toAnalysisResponse(analysis);

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, new BaseColor(37, 99, 235));
            Font headingFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, new BaseColor(30, 41, 59));
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.DARK_GRAY);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);

            double score = ar.getAtsScore() != null ? ar.getAtsScore() : 0;
            BaseColor scoreColor = score >= 70 ? new BaseColor(22, 163, 74)
                    : score >= 50 ? new BaseColor(234, 179, 8)
                    : new BaseColor(220, 38, 38);
            Font scoreFont = new Font(Font.FontFamily.HELVETICA, 36, Font.BOLD, scoreColor);

            Paragraph title = new Paragraph("ATS Analysis Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            if (ar.getCreatedAt() != null) {
                Paragraph date = new Paragraph(
                    "Generated: " + ar.getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")),
                    normalFont);
                date.setAlignment(Element.ALIGN_CENTER);
                document.add(date);
            }

            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("Resume: " + ar.getResumeFileName(), boldFont));
            if (ar.getJobTitle() != null && !ar.getJobTitle().isEmpty()) {
                document.add(new Paragraph("Job Title: " + ar.getJobTitle(), boldFont));
            }
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("ATS Score", headingFont));
            Paragraph scoreValue = new Paragraph(Math.round(score) + " / 100", scoreFont);
            scoreValue.setAlignment(Element.ALIGN_CENTER);
            document.add(scoreValue);
            document.add(Chunk.NEWLINE);

            addSection(document, headingFont, normalFont, "Matched Keywords", ar.getMatchedKeywords(), true);
            addSection(document, headingFont, normalFont, "Missing Keywords", ar.getMissingKeywords(), false);
            addSection(document, headingFont, normalFont, "Strong Points", ar.getStrongPoints(), null);
            addSection(document, headingFont, normalFont, "Areas to Improve", ar.getWeakPoints(), null);

            if (ar.getAiSuggestions() != null && !ar.getAiSuggestions().isBlank()) {
                document.add(new Paragraph("AI Suggestions", headingFont));
                String[] sugs = ar.getAiSuggestions().split("\n");
                for (String s : sugs) {
                    if (!s.isBlank()) {
                        document.add(new Paragraph("• " + s.trim(), normalFont));
                    }
                }
                document.add(Chunk.NEWLINE);
            }

            document.add(new Paragraph("Generated by AI Resume Analyzer", normalFont));
            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            logger.error("Error generating PDF report: {}", e.getMessage());
            throw new BadRequestException("Failed to generate PDF report: " + e.getMessage());
        }
    }

    private void addSection(Document doc, Font headingFont, Font normalFont,
                            String title, List<String> items, Boolean positive) throws DocumentException {
        if (items == null || items.isEmpty()) return;
        doc.add(new Paragraph(title, headingFont));
        for (String item : items) {
            String prefix = positive == null ? "• " : (positive ? "✓ " : "✗ ");
            doc.add(new Paragraph(prefix + item, normalFont));
        }
        doc.add(Chunk.NEWLINE);
    }

    private AnalysisResponse toAnalysisResponse(Analysis analysis) {
        List<String> matched = parseList(analysis.getMatchedKeywords(), ",");
        List<String> missing = parseList(analysis.getMissingKeywords(), ",");

        String suggestionsRaw = analysis.getAiSuggestions();
        String overallFeedback = "";
        String cleanedSuggestions = suggestionsRaw;

        if (suggestionsRaw != null && suggestionsRaw.contains("||FEEDBACK:")) {
            int idx = suggestionsRaw.indexOf("||FEEDBACK:");
            cleanedSuggestions = suggestionsRaw.substring(0, idx);
            overallFeedback = suggestionsRaw.substring(idx + 11);
        }

        List<String> suggestions = parseList(cleanedSuggestions, "\\|\\|");
        if (!overallFeedback.isEmpty()) {
            suggestions.add(0, "Overall: " + overallFeedback);
        }

        String suggestionsForDisplay = cleanedSuggestions != null
                ? cleanedSuggestions.replace("||", "\n• ") : "";

        List<String> strongPoints = parseList(analysis.getStrongPoints(), "\\|\\|");
        List<String> weakPoints = parseList(analysis.getWeakPoints(), "\\|\\|");

        AnalysisResponse ar = new AnalysisResponse();
        ar.setId(analysis.getId());
        ar.setResumeId(analysis.getResume().getId());
        ar.setResumeFileName(analysis.getResume().getFileName());
        ar.setJobTitle(analysis.getJobTitle());
        ar.setJobDescription(analysis.getJobDescription());
        ar.setAtsScore(analysis.getAtsScore());
        ar.setMatchedKeywords(matched);
        ar.setMissingKeywords(missing);
        ar.setAiSuggestions(suggestionsForDisplay);
        ar.setStrongPoints(strongPoints);
        ar.setWeakPoints(weakPoints);
        ar.setCreatedAt(analysis.getCreatedAt());
        return ar;
    }

    private List<String> parseList(String value, String delimiter) {
        if (value == null || value.isBlank()) return new ArrayList<>();
        return Arrays.stream(value.split(delimiter))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
