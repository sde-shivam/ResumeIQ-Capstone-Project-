package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.response.ResumeResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ResumeService {
    ResumeResponse uploadResume(MultipartFile file, String userEmail);
    List<ResumeResponse> getUserResumes(String userEmail);
    ResumeResponse getResumeById(Long resumeId, String userEmail);
    void deleteResume(Long resumeId, String userEmail);
}
