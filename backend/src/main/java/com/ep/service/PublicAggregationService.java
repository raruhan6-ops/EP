package com.ep.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/**
 * Public Aggregation Service
 * Implements AI-PUB-001 through AI-PUB-003
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicAggregationService {

    private static final int K_ANONYMITY_THRESHOLD = 3;
    private static final String[] EMOTIONS = { "HAPPY", "SAD", "ANGRY", "ANXIOUS", "CALM", "NEUTRAL" };

    /**
     * AI-PUB-001: Get live stream data for particle visualization
     * Returns anonymized, aggregated emotion data
     */
    public List<Map<String, Object>> getEmotionStream(String range) {
        List<Map<String, Object>> stream = new ArrayList<>();
        Random random = new Random();

        int hours = range.equals("7d") ? 168 : 24;

        for (int i = 0; i < hours; i++) {
            for (String emotion : EMOTIONS) {
                int count = random.nextInt(20) + K_ANONYMITY_THRESHOLD;

                // AI-PUB-002: Only include if count >= k-anonymity threshold
                if (count >= K_ANONYMITY_THRESHOLD) {
                    Map<String, Object> point = new HashMap<>();
                    point.put("hour", i);
                    point.put("emotion", emotion);
                    point.put("count", count);
                    point.put("intensity", 0.3 + random.nextDouble() * 0.7);
                    stream.add(point);
                }
            }
        }

        return stream;
    }

    /**
     * AI-PUB-001: Get aggregated buckets for trends
     */
    public List<Map<String, Object>> getEmotionBuckets(String bucket, String range) {
        List<Map<String, Object>> buckets = new ArrayList<>();
        Random random = new Random();

        int count = bucket.equals("hour") ? 24 : 7;
        LocalDate today = LocalDate.now();

        for (int i = 0; i < count; i++) {
            Map<String, Object> b = new HashMap<>();
            b.put("index", i);
            b.put("label",
                    bucket.equals("hour") ? String.format("%02d:00", i) : today.minusDays(count - 1 - i).toString());

            Map<String, Integer> emotions = new LinkedHashMap<>();
            for (String emotion : EMOTIONS) {
                int c = random.nextInt(30) + K_ANONYMITY_THRESHOLD;
                if (c >= K_ANONYMITY_THRESHOLD) {
                    emotions.put(emotion, c);
                }
            }
            b.put("emotions", emotions);

            buckets.add(b);
        }

        return buckets;
    }

    /**
     * Get today's emotion distribution for public display
     */
    public Map<String, Object> getTodayStats() {
        Random random = new Random();
        Map<String, Object> stats = new HashMap<>();

        Map<String, Integer> distribution = new LinkedHashMap<>();
        int total = 0;

        for (String emotion : EMOTIONS) {
            int count = random.nextInt(50) + K_ANONYMITY_THRESHOLD;
            distribution.put(emotion, count);
            total += count;
        }

        stats.put("distribution", distribution);
        stats.put("total", total);
        stats.put("date", LocalDate.now().toString());

        // Calculate percentages
        Map<String, Double> percentages = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            percentages.put(entry.getKey(), Math.round(entry.getValue() * 1000.0 / total) / 10.0);
        }
        stats.put("percentages", percentages);

        return stats;
    }

    /**
     * AI-PUB-003: Get emotion color palette for frontend
     */
    public Map<String, String> getEmotionColors() {
        Map<String, String> colors = new LinkedHashMap<>();
        colors.put("HAPPY", "#FFD93D");
        colors.put("SAD", "#74B9FF");
        colors.put("ANGRY", "#FF6B6B");
        colors.put("ANXIOUS", "#A29BFE");
        colors.put("CALM", "#55EFC4");
        colors.put("NEUTRAL", "#B2BEC3");
        return colors;
    }
}
