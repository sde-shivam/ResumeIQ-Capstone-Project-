package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class GroqAIService {

    private static final Logger logger = LoggerFactory.getLogger(GroqAIService.class);

    // Groq API URL - fixed, no need to change
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    // Model: llama-3.3-70b-versatile - free tier, very capable
    private static final String MODEL = "llama-3.3-70b-versatile";

    @Value("${app.groq.api.key}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String analyzeResumeWithJD(String resumeText, String jobDescription, String jobTitle) {
        // Truncate to stay within token limits (Groq free tier: 6000 tokens/min)
        String truncatedResume = resumeText.length() > 3500
                ? resumeText.substring(0, 3500) : resumeText;
        String truncatedJD = jobDescription.length() > 2500
                ? jobDescription.substring(0, 2500) : jobDescription;

        String prompt = buildPrompt(truncatedResume, truncatedJD, jobTitle);
        return callGroqAPI(prompt);
    }

    private String buildPrompt(String resumeText, String jobDescription, String jobTitle) {
        return "You are an expert ATS (Applicant Tracking System) analyzer and professional career coach with 15+ years of experience.\n\n"
             + "Carefully analyze the resume against the job description below and provide a thorough, accurate assessment.\n\n"
             + "JOB TITLE: " + (jobTitle != null && !jobTitle.isBlank() ? jobTitle : "Not specified") + "\n\n"
             + "JOB DESCRIPTION:\n" + jobDescription + "\n\n"
             + "RESUME:\n" + resumeText + "\n\n"
             + "Instructions:\n"
             + "- Be specific and accurate. Base your analysis ONLY on what is actually in the resume and JD.\n"
             + "- atsScore: Score from 0-100 based on keyword match, skills alignment, experience relevance.\n"
             + "- matchedKeywords: Skills/technologies/terms present in BOTH the resume and JD.\n"
             + "- missingKeywords: Important skills/terms from the JD that are NOT in the resume.\n"
             + "- strongPoints: 3-5 specific things the candidate does well for this role.\n"
             + "- weakPoints: 3-5 specific gaps or weaknesses for this role.\n"
             + "- suggestions: 5-7 concrete, actionable steps to improve the resume for this specific job.\n"
             + "- overallFeedback: 2-3 sentence honest summary.\n\n"
             + "Respond ONLY with a valid JSON object. No markdown fences, no explanation, no text before or after. Exact format:\n"
             + "{\n"
             + "  \"atsScore\": 72,\n"
             + "  \"matchedKeywords\": [\"Java\", \"Spring Boot\", \"REST API\"],\n"
             + "  \"missingKeywords\": [\"Docker\", \"Kubernetes\", \"AWS\"],\n"
             + "  \"strongPoints\": [\"Strong Java background with 2 years experience\", \"Experience with Spring Boot microservices\"],\n"
             + "  \"weakPoints\": [\"No cloud platform experience mentioned\", \"Missing CI/CD knowledge\"],\n"
             + "  \"suggestions\": [\"Add Docker and containerization experience\", \"Mention any AWS or cloud projects\"],\n"
             + "  \"overallFeedback\": \"Good technical foundation but needs cloud skills to be competitive for this role.\"\n"
             + "}";
    }

    private String callGroqAPI(String prompt) {
        int maxRetries = 3;
        int attempt = 0;

        while (attempt < maxRetries) {
            attempt++;
            try {
                logger.info("Groq API call attempt {}/{}", attempt, maxRetries);

                // Build request body using Jackson for proper JSON escaping
                String requestBody = buildRequestBody(prompt);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(GROQ_API_URL))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .timeout(Duration.ofSeconds(60))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                logger.info("Groq API response status: {}", response.statusCode());

                if (response.statusCode() == 429) {
                    // Rate limited - wait and retry
                    logger.warn("Groq rate limited on attempt {}. Waiting 5 seconds...", attempt);
                    Thread.sleep(5000);
                    continue;
                }

                if (response.statusCode() == 401) {
                    logger.error("Groq API unauthorized. Check your API key in application.properties.");
                    return getFallbackResponse("Invalid API key. Please check app.groq.api.key in application.properties.");
                }

                if (response.statusCode() != 200) {
                    logger.error("Groq API error {}: {}", response.statusCode(), response.body());
                    if (attempt < maxRetries) {
                        Thread.sleep(2000);
                        continue;
                    }
                    return getFallbackResponse("Groq API returned status " + response.statusCode());
                }

                // Parse the response
                JsonNode responseJson = objectMapper.readTree(response.body());
                String content = responseJson
                        .path("choices").path(0)
                        .path("message")
                        .path("content")
                        .asText();

                if (content == null || content.isBlank()) {
                    logger.error("Empty content from Groq API");
                    if (attempt < maxRetries) continue;
                    return getFallbackResponse("Empty response from Groq API");
                }

                logger.info("Groq API response received. Content length: {}", content.length());

                // Clean markdown fences if present
                content = content.trim();
                if (content.startsWith("```json")) {
                    content = content.substring(7);
                } else if (content.startsWith("```")) {
                    content = content.substring(3);
                }
                if (content.endsWith("```")) {
                    content = content.substring(0, content.length() - 3);
                }
                content = content.trim();

                // Validate it is valid JSON before returning
                try {
                    objectMapper.readTree(content); // throws if invalid JSON
                    logger.info("Groq analysis successful on attempt {}", attempt);
                    return content;
                } catch (Exception jsonEx) {
                    logger.error("Groq returned invalid JSON on attempt {}: {}", attempt, content.substring(0, Math.min(200, content.length())));
                    if (attempt < maxRetries) {
                        Thread.sleep(1000);
                        continue;
                    }
                    return getFallbackResponse("Groq returned malformed JSON.");
                }

            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return getFallbackResponse("Request interrupted.");
            } catch (Exception e) {
                logger.error("Error calling Groq API on attempt {}: {}", attempt, e.getMessage());
                if (attempt < maxRetries) {
                    try { Thread.sleep(2000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    continue;
                }
                return getFallbackResponse("Connection error: " + e.getMessage());
            }
        }

        return getFallbackResponse("All retry attempts failed.");
    }

    private String buildRequestBody(String prompt) throws Exception {
        // Build using Jackson ObjectMapper for correct JSON escaping
        com.fasterxml.jackson.databind.node.ObjectNode root = objectMapper.createObjectNode();
        root.put("model", MODEL);
        root.put("temperature", 0.3);
        root.put("max_tokens", 2048);

        com.fasterxml.jackson.databind.node.ArrayNode messages = objectMapper.createArrayNode();

        com.fasterxml.jackson.databind.node.ObjectNode systemMsg = objectMapper.createObjectNode();
        systemMsg.put("role", "system");
        systemMsg.put("content", "You are an expert ATS analyzer. Always respond with valid JSON only. No markdown, no extra text.");
        messages.add(systemMsg);

        com.fasterxml.jackson.databind.node.ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);
        messages.add(userMsg);

        root.set("messages", messages);
        return objectMapper.writeValueAsString(root);
    }

    private String getFallbackResponse(String reason) {
        logger.error("Groq fallback triggered: {}", reason);
        return "{"
             + "\"atsScore\":0,"
             + "\"matchedKeywords\":[],"
             + "\"missingKeywords\":[],"
             + "\"strongPoints\":[\"Analysis unavailable - " + reason.replace("\"", "'") + "\"],"
             + "\"weakPoints\":[\"Could not connect to Groq AI service\"],"
             + "\"suggestions\":[\"Verify your Groq API key in application.properties\","
             + "\"Get a free key at https://console.groq.com\","
             + "\"Restart the backend after updating the key\"],"
             + "\"overallFeedback\":\"AI analysis failed: " + reason.replace("\"", "'") + "\""
             + "}";
    }
}
