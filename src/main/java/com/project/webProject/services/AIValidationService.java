package com.project.webProject.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.webProject.entities.Publication;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.repositories.PublicationRepository;
import lombok.Builder;
import lombok.Data;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIValidationService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String model;

    @Value("${ai.validation.score.threshold:70}")
    private int scoreThreshold;

    @Value("${ai.validation.similarity.threshold:0.50}")
    private double similarityThreshold;

    @Autowired
    private PublicationRepository publicationRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    // Max chars extracted from a PDF sent to the LLM (≈ 1 000 tokens — stays well within limits)
    private static final int PDF_EXCERPT_LIMIT = 4000;

    // -------------------------------------------------------------------------
    // Inner result types
    // -------------------------------------------------------------------------

    @Data
    @Builder
    public static class LLMValidationResult {
        private int score;
        private boolean passed;
        private String feedback;
        private Map<String, String> details;
    }

    @Data
    @Builder
    public static class DuplicateCheckResult {
        private boolean duplicate;
        private double maxSimilarity;
        private Long similarPublicationId;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Generates an academic abstract.
     * If a PDF is available its extracted text is used as the primary source;
     * otherwise falls back to title + keywords + domain.
     */
    public String generateAbstract(Publication pub) {
        return callGroq(buildAbstractPrompt(pub), false).trim();
    }

    /**
     * Scores the publication (0-100) on academic quality.
     * Includes PDF content in the analysis when available.
     */
    public LLMValidationResult validateWithLLM(Publication pub) {
        String jsonText = callGroq(buildValidationPrompt(pub), true);
        return parseLLMResult(jsonText);
    }

    /**
     * Detects duplicates using Jaccard word-overlap similarity.
     * Uses title + abstract + keywords + PDF text for maximum accuracy.
     */
    public DuplicateCheckResult checkDuplicate(Publication pub) {
        // Check against both PUBLISHED and PENDING_REVIEW to catch duplicates already in the queue
        List<Publication> candidates = publicationRepository.findByStatusIn(
                List.of(PublicationStatus.PUBLISHED, PublicationStatus.PENDING_REVIEW));

        String newTitle = pub.getTitle() != null ? pub.getTitle().toLowerCase().trim() : "";
        Set<String> newWords = tokenize(buildComparisonText(pub));

        double maxSimilarity = 0.0;
        Long mostSimilarId = null;

        for (Publication existing : candidates) {
            if (existing.getId().equals(pub.getId())) continue; // don't compare against itself

            // Exact title match is an immediate duplicate regardless of content similarity
            String existingTitle = existing.getTitle() != null ? existing.getTitle().toLowerCase().trim() : "";
            if (!newTitle.isEmpty() && newTitle.equals(existingTitle)) {
                return DuplicateCheckResult.builder()
                        .duplicate(true)
                        .maxSimilarity(1.0)
                        .similarPublicationId(existing.getId())
                        .build();
            }

            Set<String> existingWords = tokenize(buildComparisonText(existing));
            double sim = jaccardSimilarity(newWords, existingWords);
            if (sim > maxSimilarity) {
                maxSimilarity = sim;
                mostSimilarId = existing.getId();
            }
        }

        return DuplicateCheckResult.builder()
                .duplicate(maxSimilarity >= similarityThreshold)
                .maxSimilarity(maxSimilarity)
                .similarPublicationId(mostSimilarId)
                .build();
    }

    // -------------------------------------------------------------------------
    // PDF extraction
    // -------------------------------------------------------------------------

    /**
     * Extracts plain text from the stored PDF file.
     * Returns null silently if the file is missing or unreadable —
     * callers fall back to metadata-only mode.
     */
    String extractPdfText(String pdfUrl) {
        if (pdfUrl == null || pdfUrl.isBlank()) return null;
        File file = new File(System.getProperty("user.dir") + pdfUrl);
        if (!file.exists()) return null;
        try (PDDocument doc = Loader.loadPDF(file)) {
            String text = new PDFTextStripper().getText(doc);
            return text.length() > PDF_EXCERPT_LIMIT ? text.substring(0, PDF_EXCERPT_LIMIT) : text;
        } catch (Throwable t) {
            // Catches both Exception and NoClassDefFoundError (PDFBox not yet on classpath)
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Groq HTTP call  (OpenAI-compatible format)
    // -------------------------------------------------------------------------

    private String callGroq(String prompt, boolean jsonMode) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> message = Map.of("role", "user", "content", prompt);
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", List.of(message));
        body.put("temperature", 0);
        if (jsonMode) {
            body.put("response_format", Map.of("type", "json_object"));
        }

        try {
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            String response = restTemplate.postForObject(GROQ_URL, request, String.class);
            JsonNode root = objectMapper.readTree(response);
            return root.at("/choices/0/message/content").asText();
        } catch (Exception e) {
            throw new RuntimeException("Groq API call failed: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------------------------
    // Prompt builders
    // -------------------------------------------------------------------------

    private String buildAbstractPrompt(Publication pub) {
        String domain  = pub.getDomain() != null ? pub.getDomain().getName() : "General";
        String pdfText = extractPdfText(pub.getPdfUrl());

        if (pdfText != null) {
            return String.format("""
                    You are an academic writing assistant. Generate a structured academic abstract
                    based on the actual paper content provided below.

                    Paper details:
                    - Title: %s
                    - Keywords: %s
                    - Research Domain: %s

                    Paper content (excerpt):
                    %s

                    Requirements:
                    - Length: 150-300 words
                    - Structure: Background, Problem/Objective, Methodology, Results, Conclusion
                    - Formal academic language, written in third person
                    - Do NOT include the title or any heading in your response

                    Return ONLY the abstract text with no additional commentary.
                    """, pub.getTitle(),
                    pub.getKeywords() != null ? pub.getKeywords() : "Not provided",
                    domain, pdfText);
        }

        return String.format("""
                You are an academic writing assistant. Generate a structured academic abstract.

                Publication details:
                - Title: %s
                - Keywords: %s
                - Research Domain: %s

                Requirements:
                - Length: 150-300 words
                - Structure: Background, Problem/Objective, Methodology, Results, Conclusion
                - Formal academic language, written in third person
                - Do NOT include the title or any heading in your response

                Return ONLY the abstract text with no additional commentary.
                """, pub.getTitle(),
                pub.getKeywords() != null ? pub.getKeywords() : "Not provided",
                domain);
    }

    private String buildValidationPrompt(Publication pub) {
        String domain  = pub.getDomain() != null ? pub.getDomain().getName() : "General";
        String pdfText = extractPdfText(pub.getPdfUrl());

        String pdfSection = (pdfText != null)
                ? "\n- Paper content (excerpt):\n" + pdfText
                : "";

        return String.format("""
                You are an academic publication validator. Evaluate the publication below and return a JSON object.

                Publication:
                - Title: %s
                - Abstract: %s
                - Keywords: %s
                - Domain: %s%s

                Scoring criteria (25 points each, total 100):
                1. abstractStructure: Abstract contains background, methodology, results, and conclusion
                2. keywordsRelevance: Keywords match the title and declared domain
                3. coherence: Title, abstract%s are aligned in topic and scope
                4. academicTone: Professional, formal academic language throughout

                Return ONLY this JSON:
                {
                  "score": <integer 0-100>,
                  "feedback": "<2-3 sentence overall assessment>",
                  "details": {
                    "abstractStructure": "<Good/Fair/Poor: brief explanation>",
                    "keywordsRelevance": "<Good/Fair/Poor: brief explanation>",
                    "coherence": "<Good/Fair/Poor: brief explanation>",
                    "academicTone": "<Good/Fair/Poor: brief explanation>"
                  }
                }
                """,
                pub.getTitle(),
                pub.getAbstractText(),
                pub.getKeywords() != null ? pub.getKeywords() : "Not provided",
                domain,
                pdfSection,
                pdfText != null ? ", and paper content" : "");
    }

    // -------------------------------------------------------------------------
    // Text similarity  (Jaccard on meaningful words)
    // -------------------------------------------------------------------------

    /**
     * Builds the comparison corpus: metadata fields + PDF text when available.
     * The richer the text, the more accurate the duplicate detection.
     */
    private String buildComparisonText(Publication pub) {
        StringBuilder sb = new StringBuilder();
        if (pub.getTitle() != null)        sb.append(pub.getTitle()).append(" ");
        if (pub.getAbstractText() != null) sb.append(pub.getAbstractText()).append(" ");
        if (pub.getKeywords() != null)     sb.append(pub.getKeywords()).append(" ");
        String pdfText = extractPdfText(pub.getPdfUrl());
        if (pdfText != null)               sb.append(pdfText);
        return sb.toString();
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Collections.emptySet();
        return Arrays.stream(
                text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+"))
                .filter(w -> w.length() > 3)
                .collect(Collectors.toSet());
    }

    private double jaccardSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return 1.0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    // -------------------------------------------------------------------------
    // JSON parsing
    // -------------------------------------------------------------------------

    private LLMValidationResult parseLLMResult(String jsonText) {
        try {
            String cleaned = jsonText.trim();
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "").replaceAll("```\\s*$", "").trim();
            }
            JsonNode root = objectMapper.readTree(cleaned);
            int score    = root.at("/score").asInt(0);
            String feedback = root.at("/feedback").asText("");
            JsonNode detailsNode = root.at("/details");

            Map<String, String> details = new HashMap<>();
            if (detailsNode.isObject()) {
                detailsNode.properties().forEach(e -> details.put(e.getKey(), e.getValue().asText()));
            }

            return LLMValidationResult.builder()
                    .score(score)
                    .passed(score >= scoreThreshold)
                    .feedback(feedback)
                    .details(details)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LLM validation response: " + e.getMessage(), e);
        }
    }
}
