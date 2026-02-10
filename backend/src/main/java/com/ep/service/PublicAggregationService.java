package com.ep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ep.entity.EmotionAggBucket;
import com.ep.repository.EmotionAggBucketMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Public Aggregation Service
 * Implements AI-PUB-001 through AI-PUB-003
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicAggregationService {

    private final EmotionAggBucketMapper aggBucketMapper;

    private static final int K_ANONYMITY_THRESHOLD = 3;
    private static final String[] EMOTIONS = { "HAPPY", "SAD", "ANGRY", "ANXIOUS", "CALM", "NEUTRAL" };

    /**
     * Update aggregate buckets for a specific emotion event
     * Call this async after diary analysis or quick log
     */
    @Transactional
    public void updateAggregate(String emotion, int count) {
        LocalDateTime now = LocalDateTime.now();

        // Update HOUR bucket
        LocalDateTime hourStart = now.truncatedTo(ChronoUnit.HOURS);
        updateBucket("HOUR", hourStart, emotion, count);

        // Update DAY bucket
        LocalDateTime dayStart = now.truncatedTo(ChronoUnit.DAYS);
        updateBucket("DAY", dayStart, emotion, count);
    }

    private void updateBucket(String type, LocalDateTime start, String emotion, int count) {
        // Try to increment first
        int updated = aggBucketMapper.incrementCount(type, start, emotion);

        // If not exists, insert
        if (updated == 0) {
            try {
                EmotionAggBucket bucket = new EmotionAggBucket();
                bucket.setBucketType(type);
                bucket.setBucketStart(start);
                bucket.setEmotionLabel(emotion);
                bucket.setCount(count);
                bucket.setUpdatedAt(LocalDateTime.now());
                aggBucketMapper.insert(bucket);
            } catch (Exception e) {
                // Handle race condition (duplicate key) -> fallback to increment
                aggBucketMapper.incrementCount(type, start, emotion);
            }
        }
    }

    /**
     * AI-PUB-001: Get live stream data for particle visualization
     * Returns anonymized, aggregated emotion data
     */
    public List<Map<String, Object>> getEmotionStream(String range) {
        // For stream, we use the buckets to generate particles
        // This is a simplification; in a real system we might want true stream
        // But here we rely on the buckets
        return getEmotionBuckets("hour", range);
    }

    /**
     * AI-PUB-001: Get aggregated buckets for trends
     */
    public List<Map<String, Object>> getEmotionBuckets(String bucketType, String range) {
        LocalDateTime start;
        String type;

        if ("hour".equalsIgnoreCase(bucketType)) {
            type = "HOUR";
            int hours = "7d".equals(range) ? 168 : 24;
            start = LocalDateTime.now().minusHours(hours);
        } else {
            type = "DAY";
            int days = "30d".equals(range) ? 30 : 7;
            start = LocalDateTime.now().minusDays(days);
        }

        LambdaQueryWrapper<EmotionAggBucket> query = new LambdaQueryWrapper<>();
        query.eq(EmotionAggBucket::getBucketType, type)
                .ge(EmotionAggBucket::getBucketStart, start)
                .orderByAsc(EmotionAggBucket::getBucketStart);

        List<EmotionAggBucket> buckets = aggBucketMapper.selectList(query);

        // Group by time
        Map<LocalDateTime, Map<String, Integer>> grouped = new TreeMap<>();
        for (EmotionAggBucket b : buckets) {
            grouped.computeIfAbsent(b.getBucketStart(), k -> new HashMap<>())
                    .put(b.getEmotionLabel(), b.getCount());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        int index = 0;

        // Fill in missing holes if needed, or just return available data
        // For MVP returning available data is fine, but frontend might expect
        // continuous
        // Let's iterate over the expected range to ensuring zero-filling

        LocalDateTime current = start.truncatedTo(type.equals("HOUR") ? ChronoUnit.HOURS : ChronoUnit.DAYS);
        LocalDateTime end = LocalDateTime.now();

        while (!current.isAfter(end)) {
            Map<String, Object> point = new HashMap<>();
            point.put("index", index++);

            if (type.equals("HOUR")) {
                point.put("label", current.format(DateTimeFormatter.ofPattern("HH:00")));
                point.put("fullTime", current.toString());
            } else {
                point.put("label", current.format(DateTimeFormatter.ofPattern("MM-dd")));
                point.put("fullTime", current.toString());
            }

            Map<String, Integer> emotions = grouped.getOrDefault(current, new HashMap<>());

            // K-Anonymity filtering
            Map<String, Integer> filteredEmotions = new LinkedHashMap<>();
            for (String emotion : EMOTIONS) {
                int count = emotions.getOrDefault(emotion, 0);
                if (count >= K_ANONYMITY_THRESHOLD) {
                    filteredEmotions.put(emotion, count);
                }
            }
            point.put("emotions", filteredEmotions);

            result.add(point);

            if (type.equals("HOUR")) {
                current = current.plusHours(1);
            } else {
                current = current.plusDays(1);
            }
        }

        return result;
    }

    /**
     * Get today's emotion distribution for public display
     */
    public Map<String, Object> getTodayStats() {
        LocalDateTime todayStart = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);

        LambdaQueryWrapper<EmotionAggBucket> query = new LambdaQueryWrapper<>();
        query.eq(EmotionAggBucket::getBucketType, "DAY")
                .eq(EmotionAggBucket::getBucketStart, todayStart);

        List<EmotionAggBucket> buckets = aggBucketMapper.selectList(query);

        Map<String, Integer> distribution = new LinkedHashMap<>();
        int total = 0;

        for (EmotionAggBucket b : buckets) {
            if (b.getCount() >= K_ANONYMITY_THRESHOLD) {
                distribution.put(b.getEmotionLabel(), b.getCount());
                total += b.getCount();
            }
        }

        // Ensure all emotions are present (even if 0, though filtered by K-anonymity if
        // strictly applied to 0?)
        // Spec says: "display only if count >= K". So 0 is hidden.

        Map<String, Object> stats = new HashMap<>();
        stats.put("distribution", distribution);
        stats.put("total", total);
        stats.put("date", LocalDate.now().toString());

        // Calculate percentages
        Map<String, Double> percentages = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            percentages.put(entry.getKey(), total > 0 ? Math.round(entry.getValue() * 1000.0 / total) / 10.0 : 0.0);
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
