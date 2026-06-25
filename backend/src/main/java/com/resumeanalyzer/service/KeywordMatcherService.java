package com.resumeanalyzer.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KeywordMatcherService {

    private static final Set<String> TECH_KEYWORDS = new HashSet<>(Arrays.asList(
        "java", "python", "javascript", "typescript", "react", "angular", "vue",
        "spring", "spring boot", "hibernate", "jpa", "rest", "api", "restful",
        "microservices", "docker", "kubernetes", "aws", "azure", "gcp",
        "mysql", "postgresql", "mongodb", "redis", "kafka", "rabbitmq",
        "git", "maven", "gradle", "junit", "testing", "agile", "scrum",
        "html", "css", "node", "express", "sql", "nosql", "linux",
        "ci/cd", "jenkins", "devops", "security", "jwt", "oauth",
        "machine learning", "ai", "data science", "algorithms", "data structures",
        "spring security", "spring data", "rest api", "web services", "json",
        "xml", "gradle", "tomcat", "intellij", "eclipse", "vscode"
    ));

    public List<String> extractKeywords(String text) {
        if (text == null || text.isEmpty()) return new ArrayList<>();

        String lower = text.toLowerCase();
        Set<String> found = new LinkedHashSet<>();

        for (String keyword : TECH_KEYWORDS) {
            if (lower.contains(keyword)) {
                found.add(keyword);
            }
        }

        String[] words = text.split("[\\s,;.()\\[\\]{}\"'|\\-/\\\\]+");
        for (String word : words) {
            if (word.length() >= 2 && word.length() <= 30) {
                if (word.matches("[A-Z]{2,10}")) {
                    found.add(word.toLowerCase());
                }
            }
        }

        return new ArrayList<>(found);
    }

    public List<String> findMatchedKeywords(String resumeText, String jdText) {
        List<String> resumeKeywords = extractKeywords(resumeText);
        List<String> jdKeywords = extractKeywords(jdText);
        Set<String> resumeSet = new HashSet<>(resumeKeywords);
        return jdKeywords.stream().filter(resumeSet::contains).distinct().collect(Collectors.toList());
    }

    public List<String> findMissingKeywords(String resumeText, String jdText) {
        List<String> resumeKeywords = extractKeywords(resumeText);
        List<String> jdKeywords = extractKeywords(jdText);
        Set<String> resumeSet = new HashSet<>(resumeKeywords);
        return jdKeywords.stream().filter(kw -> !resumeSet.contains(kw)).distinct().collect(Collectors.toList());
    }

    public double calculateBasicAtsScore(List<String> matched, List<String> missing) {
        int total = matched.size() + missing.size();
        if (total == 0) return 0.0;
        return Math.round(((double) matched.size() / total) * 100.0 * 10) / 10.0;
    }
}
