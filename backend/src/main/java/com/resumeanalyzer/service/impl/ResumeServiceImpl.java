package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.response.ResumeResponse;
import com.resumeanalyzer.entity.Resume;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.BadRequestException;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.service.PdfExtractorService;
import com.resumeanalyzer.service.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ResumeServiceImpl implements ResumeService {

    private static final Logger logger = LoggerFactory.getLogger(ResumeServiceImpl.class);

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PdfExtractorService pdfExtractorService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public ResumeResponse uploadResume(MultipartFile file, String userEmail) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please provide a valid file");
        }

        String filename = file.getOriginalFilename();
        if (filename == null ||
            (!filename.toLowerCase().endsWith(".pdf") && !filename.toLowerCase().endsWith(".docx"))) {
            throw new BadRequestException("Only PDF and DOCX files are supported");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String extractedText = pdfExtractorService.extractText(file);
        String savedFileName = UUID.randomUUID() + "_" + filename;
        String filePath = saveFile(file, savedFileName);

        Resume resume = Resume.builder()
                .user(user)
                .fileName(filename)
                .filePath(filePath)
                .extractedText(extractedText)
                .build();

        resume = resumeRepository.save(resume);
        logger.info("Resume saved id={} for user={}", resume.getId(), userEmail);

        return toResumeResponse(resume);
    }

    @Override
    public List<ResumeResponse> getUserResumes(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return resumeRepository.findByUserIdOrderByUploadedAtDesc(user.getId())
                .stream().map(this::toResumeResponse).collect(Collectors.toList());
    }

    @Override
    public ResumeResponse getResumeById(Long resumeId, String userEmail) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }
        return toResumeResponse(resume);
    }

    @Override
    public void deleteResume(Long resumeId, String userEmail) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Access denied");
        }

        try {
            Files.deleteIfExists(Paths.get(resume.getFilePath()));
        } catch (IOException e) {
            logger.warn("Could not delete file: {}", resume.getFilePath());
        }

        resumeRepository.delete(resume);
    }

    private String saveFile(MultipartFile file, String fileName) {
        try {
            // Always resolve to absolute path — fixes Windows/Tomcat relative path issue
            Path uploadPath;
            Path configured = Paths.get(uploadDir);
            if (configured.isAbsolute()) {
                uploadPath = configured;
            } else {
                // Place uploads folder next to the jar / project root
                uploadPath = Paths.get(System.getProperty("user.dir"), uploadDir);
            }

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            logger.info("Saving file to: {}", filePath.toAbsolutePath());

            // Use Files.copy with InputStream — reliable on all platforms including Windows
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            return filePath.toAbsolutePath().toString();

        } catch (IOException e) {
            logger.error("Failed to save file: {}", e.getMessage());
            throw new BadRequestException("Failed to save file: " + e.getMessage());
        }
    }

    private ResumeResponse toResumeResponse(Resume resume) {
        int analysisCount = resume.getAnalyses() != null ? resume.getAnalyses().size() : 0;
        return ResumeResponse.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .extractedText(resume.getExtractedText())
                .uploadedAt(resume.getUploadedAt())
                .analysisCount(analysisCount)
                .build();
    }
}
