package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    /**
     * FUN-401: Emotion trend data for line chart
     */
    @GetMapping("/emotion/trend")
    public ApiResponse<List<Map<String, Object>>> getEmotionTrend(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "7d") String range) {

        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        Random random = new Random();

        int days = range.equals("30d") ? 30 : 7;
        for (int i = days - 1; i >= 0; i--) {
            Map<String, Object> point = new HashMap<>();
            point.put("date", today.minusDays(i).toString());
            point.put("score", 2 + random.nextDouble() * 3); // 2-5 range
            point.put("count", random.nextInt(5) + 1);
            trend.add(point);
        }

        return ApiResponse.success(trend);
    }

    /**
     * FUN-402/403: Emotion distribution for pie/heatmap
     */
    @GetMapping("/emotion/distribution")
    public ApiResponse<Map<String, Object>> getEmotionDistribution(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "30d") String range) {

        Map<String, Object> result = new HashMap<>();

        // Distribution by emotion
        Map<String, Integer> byEmotion = new LinkedHashMap<>();
        byEmotion.put("HAPPY", 35);
        byEmotion.put("CALM", 25);
        byEmotion.put("SAD", 15);
        byEmotion.put("ANXIOUS", 12);
        byEmotion.put("ANGRY", 8);
        byEmotion.put("NEUTRAL", 5);
        result.put("distribution", byEmotion);

        // Heatmap data (day x week)
        List<List<Integer>> heatmap = new ArrayList<>();
        Random random = new Random();
        for (int week = 0; week < 12; week++) {
            List<Integer> weekData = new ArrayList<>();
            for (int day = 0; day < 7; day++) {
                weekData.add(random.nextInt(5));
            }
            heatmap.add(weekData);
        }
        result.put("heatmap", heatmap);

        return ApiResponse.success(result);
    }

    /**
     * Personal summary stats
     */
    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> getSummary(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "30d") String range) {

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalEntries", 42);
        summary.put("averageMood", 3.7);
        summary.put("dominantEmotion", "HAPPY");
        summary.put("streakDays", 7);
        summary.put("lastEntry", LocalDate.now().toString());

        return ApiResponse.success(summary);
    }
}
