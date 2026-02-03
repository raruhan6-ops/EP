package com.ep.integration;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

/**
 * Aliyun NLP Sentiment Analysis Client
 * Implements AI-ANA-001 through AI-ANA-004 from the spec
 */
@Component
@RequiredArgsConstructor
public class AliyunSentimentClient {

    private static final Logger log = LoggerFactory.getLogger(AliyunSentimentClient.class);

    @Value("${aliyun.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.nlp-endpoint:https://alinlp.cn-shanghai.aliyuncs.com}")
    private String endpoint;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final int MAX_RETRIES = 2;
    private static final int TIMEOUT_MS = 5000;

    /**
     * Analyze text sentiment with retry logic
     */
    public AnalysisResult analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return AnalysisResult.unknown();
        }

        // Truncate to 1000 chars for API limits
        String truncated = text.length() > 1000 ? text.substring(0, 1000) : text;

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                return callAliyunApi(truncated);
            } catch (Exception e) {
                log.warn("Sentiment analysis attempt {} failed: {}", attempt + 1, e.getMessage());
                if (attempt < MAX_RETRIES) {
                    sleep(1000 * (attempt + 1)); // Exponential backoff
                }
            }
        }

        // Circuit breaker: return UNKNOWN on failure
        log.error("All sentiment analysis attempts failed, returning UNKNOWN");
        return AnalysisResult.unknown();
    }

    private AnalysisResult callAliyunApi(String text) throws Exception {
        // Check if credentials are configured
        if (accessKeyId == null || accessKeyId.isEmpty()) {
            log.debug("Aliyun credentials not configured, using mock analysis");
            return mockAnalysis(text);
        }

        // Build Aliyun API request
        Map<String, String> params = new TreeMap<>();
        params.put("Action", "GetSentiment");
        params.put("Format", "JSON");
        params.put("Version", "2020-06-29");
        params.put("AccessKeyId", accessKeyId);
        params.put("SignatureMethod", "HMAC-SHA1");
        params.put("Timestamp", getIso8601Timestamp());
        params.put("SignatureVersion", "1.0");
        params.put("SignatureNonce", UUID.randomUUID().toString());
        params.put("Text", text);
        params.put("ServiceCode", "alinlp");

        // Generate signature
        String signature = generateSignature(params);
        params.put("Signature", signature);

        // Build URL
        StringBuilder url = new StringBuilder(endpoint + "?");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            url.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                    .append("&");
        }

        // Make request
        ResponseEntity<Map> response = restTemplate.getForEntity(url.toString(), Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            return parseResponse(response.getBody());
        }

        throw new RuntimeException("API returned non-OK status: " + response.getStatusCode());
    }

    /**
     * Mock analysis for development/testing when API is not configured
     */
    private AnalysisResult mockAnalysis(String text) {
        String lowerText = text.toLowerCase();

        // Simple keyword-based mock analysis
        if (containsAny(lowerText, "happy", "joy", "excited", "great", "wonderful", "love", "开心", "高兴", "快乐")) {
            return new AnalysisResult("HAPPY", new BigDecimal("0.75"), new BigDecimal("0.85"), extractKeywords(text));
        }
        if (containsAny(lowerText, "sad", "depressed", "down", "unhappy", "crying", "难过", "伤心", "悲伤")) {
            return new AnalysisResult("SAD", new BigDecimal("-0.6"), new BigDecimal("0.80"), extractKeywords(text));
        }
        if (containsAny(lowerText, "angry", "furious", "mad", "annoyed", "frustrated", "生气", "愤怒")) {
            return new AnalysisResult("ANGRY", new BigDecimal("-0.8"), new BigDecimal("0.82"), extractKeywords(text));
        }
        if (containsAny(lowerText, "anxious", "worried", "nervous", "stress", "panic", "焦虑", "紧张", "担心")) {
            return new AnalysisResult("ANXIOUS", new BigDecimal("-0.4"), new BigDecimal("0.78"), extractKeywords(text));
        }
        if (containsAny(lowerText, "calm", "peaceful", "relaxed", "serene", "tranquil", "平静", "放松")) {
            return new AnalysisResult("CALM", new BigDecimal("0.5"), new BigDecimal("0.83"), extractKeywords(text));
        }

        return new AnalysisResult("NEUTRAL", new BigDecimal("0.0"), new BigDecimal("0.70"), extractKeywords(text));
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword))
                return true;
        }
        return false;
    }

    private List<String> extractKeywords(String text) {
        // Simple keyword extraction (first 5 significant words)
        String[] words = text.split("\\s+");
        List<String> keywords = new ArrayList<>();
        for (String word : words) {
            if (word.length() > 3 && keywords.size() < 5) {
                keywords.add(word.replaceAll("[^a-zA-Z\u4e00-\u9fa5]", ""));
            }
        }
        return keywords;
    }

    private AnalysisResult parseResponse(Map<?, ?> body) {
        try {
            Map<?, ?> data = (Map<?, ?>) body.get("Data");
            if (data == null) {
                return AnalysisResult.unknown();
            }

            String sentiment = (String) data.get("Sentiment");
            Number score = (Number) data.get("Score");
            Number confidence = (Number) data.get("Confidence");

            String emotionLabel = mapSentimentToEmotion(sentiment, score != null ? score.doubleValue() : 0);

            return new AnalysisResult(
                    emotionLabel,
                    score != null ? BigDecimal.valueOf(score.doubleValue()) : BigDecimal.ZERO,
                    confidence != null ? BigDecimal.valueOf(confidence.doubleValue()) : new BigDecimal("0.5"),
                    List.of() // Keywords would come from separate API call
            );
        } catch (Exception e) {
            log.error("Failed to parse Aliyun response", e);
            return AnalysisResult.unknown();
        }
    }

    private String mapSentimentToEmotion(String sentiment, double score) {
        if (sentiment == null)
            return "NEUTRAL";

        return switch (sentiment.toLowerCase()) {
            case "positive" -> score > 0.6 ? "HAPPY" : "CALM";
            case "negative" -> score < -0.6 ? "SAD" : "ANXIOUS";
            default -> "NEUTRAL";
        };
    }

    private String generateSignature(Map<String, String> params) throws Exception {
        StringBuilder canonicalQuery = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (canonicalQuery.length() > 0)
                canonicalQuery.append("&");
            canonicalQuery.append(percentEncode(entry.getKey()))
                    .append("=")
                    .append(percentEncode(entry.getValue()));
        }

        String stringToSign = "GET&%2F&" + percentEncode(canonicalQuery.toString());

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec((accessKeySecret + "&").getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(signData);
    }

    private String percentEncode(String value) throws Exception {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }

    private String getIso8601Timestamp() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        return df.format(Date.from(Instant.now()));
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Analysis result record
     */
    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class AnalysisResult {
        private final String emotionLabel; // HAPPY|SAD|ANGRY|ANXIOUS|CALM|NEUTRAL|UNKNOWN
        private final BigDecimal sentimentScore; // -1.0 to 1.0
        private final BigDecimal confidence; // 0.0 to 1.0
        private final List<String> keywords;

        public static AnalysisResult unknown() {
            return new AnalysisResult("UNKNOWN", BigDecimal.ZERO, new BigDecimal("0.0"), List.of());
        }
    }
}
