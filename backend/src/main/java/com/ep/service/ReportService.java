package com.ep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ep.entity.Diary;
import com.ep.entity.DiaryEmotionResult;
import com.ep.entity.EmotionReport;
import com.ep.repository.DiaryEmotionResultMapper;
import com.ep.repository.DiaryMapper;
import com.ep.repository.EmotionReportMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Report Service
 * Implements AI-REP-101 through AI-REP-202
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final EmotionReportMapper reportMapper;
    private final DiaryMapper diaryMapper;
    private final DiaryEmotionResultMapper emotionResultMapper;
    private final ObjectMapper objectMapper;

    /**
     * AI-REP-101: Generate daily report
     */
    public EmotionReport generateDailyReport(Long userId, LocalDate date) {
        LocalDate start = date;
        LocalDate end = date;

        // Get diaries for the day
        List<Diary> diaries = getDiariesInRange(userId, start, end);
        Map<String, Integer> emotionCounts = countEmotions(diaries);

        String dominantEmotion = emotionCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("NEUTRAL");

        // Generate report content
        String content = generateDailyContent(date, diaries.size(), dominantEmotion, emotionCounts);

        EmotionReport report = new EmotionReport();
        report.setUserId(userId);
        report.setReportType("DAILY");
        report.setPeriodStart(start);
        report.setPeriodEnd(end);
        report.setReportContent(content);
        report.setTopEmotions(toJson(emotionCounts));
        report.setCreatedAt(LocalDateTime.now());

        reportMapper.insert(report);
        return report;
    }

    /**
     * AI-REP-102: Generate weekly report
     */
    public EmotionReport generateWeeklyReport(Long userId, LocalDate endDate) {
        LocalDate start = endDate.minusDays(6);
        LocalDate end = endDate;

        List<Diary> diaries = getDiariesInRange(userId, start, end);
        Map<String, Integer> emotionCounts = countEmotions(diaries);

        List<String> topEmotions = emotionCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        String content = generateWeeklyContent(start, end, diaries.size(), topEmotions, emotionCounts);

        EmotionReport report = new EmotionReport();
        report.setUserId(userId);
        report.setReportType("WEEKLY");
        report.setPeriodStart(start);
        report.setPeriodEnd(end);
        report.setReportContent(content);
        report.setTopEmotions(toJson(emotionCounts));
        report.setCreatedAt(LocalDateTime.now());

        reportMapper.insert(report);
        return report;
    }

    /**
     * AI-REP-202: Generate keyword-based report
     */
    public EmotionReport generateKeywordReport(Long userId, String keyword) {
        // Search diaries containing keyword
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getUserId, userId)
                .like(Diary::getContent, keyword)
                .orderByDesc(Diary::getCreatedAt)
                .last("LIMIT 50");

        List<Diary> diaries = diaryMapper.selectList(wrapper);
        Map<String, Integer> emotionCounts = countEmotions(diaries);

        String content = generateKeywordContent(keyword, diaries.size(), emotionCounts);

        EmotionReport report = new EmotionReport();
        report.setUserId(userId);
        report.setReportType("KEYWORD");
        report.setReportContent(content);
        report.setKeywords(toJson(List.of(keyword)));
        report.setTopEmotions(toJson(emotionCounts));
        report.setCreatedAt(LocalDateTime.now());

        reportMapper.insert(report);
        return report;
    }

    /**
     * Get recent reports for user
     */
    public List<EmotionReport> getRecentReports(Long userId, int limit) {
        return reportMapper.findRecentByUserId(userId, limit);
    }

    private List<Diary> getDiariesInRange(Long userId, LocalDate start, LocalDate end) {
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getUserId, userId)
                .ge(Diary::getCreatedAt, start.atStartOfDay())
                .le(Diary::getCreatedAt, end.plusDays(1).atStartOfDay())
                .orderByDesc(Diary::getCreatedAt);
        return diaryMapper.selectList(wrapper);
    }

    private Map<String, Integer> countEmotions(List<Diary> diaries) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Diary diary : diaries) {
            DiaryEmotionResult result = emotionResultMapper.findLatestByDiaryId(diary.getId());
            String emotion = result != null ? result.getEmotionLabel() : "NEUTRAL";
            counts.merge(emotion, 1, Integer::sum);
        }
        return counts;
    }

    private String generateDailyContent(LocalDate date, int entryCount, String dominant,
            Map<String, Integer> emotions) {
        StringBuilder sb = new StringBuilder();
        sb.append("📅 **Daily Reflection - ").append(date).append("**\n\n");

        if (entryCount == 0) {
            sb.append("No entries recorded today. Tomorrow is a new opportunity to reflect!\n");
        } else {
            sb.append("You recorded **").append(entryCount).append(" entr").append(entryCount == 1 ? "y" : "ies")
                    .append("** today.\n\n");
            sb.append("**Dominant Emotion:** ").append(getEmotionEmoji(dominant)).append(" ").append(dominant)
                    .append("\n\n");

            if (!emotions.isEmpty()) {
                sb.append("**Emotion Breakdown:**\n");
                emotions.forEach((e, c) -> sb.append("- ").append(getEmotionEmoji(e)).append(" ").append(e).append(": ")
                        .append(c).append("\n"));
            }

            sb.append("\n💡 **Insight:** ").append(getInsightForEmotion(dominant));
        }

        return sb.toString();
    }

    private String generateWeeklyContent(LocalDate start, LocalDate end, int entryCount, List<String> top,
            Map<String, Integer> emotions) {
        StringBuilder sb = new StringBuilder();
        sb.append("📊 **Weekly Summary: ").append(start).append(" to ").append(end).append("**\n\n");

        sb.append("This week you recorded **").append(entryCount).append(" entries**.\n\n");

        if (!top.isEmpty()) {
            sb.append("**Top Emotions:**\n");
            for (int i = 0; i < top.size(); i++) {
                sb.append(i + 1).append(". ").append(getEmotionEmoji(top.get(i))).append(" ").append(top.get(i))
                        .append("\n");
            }
            sb.append("\n");
        }

        int total = emotions.values().stream().mapToInt(Integer::intValue).sum();
        if (total > 0) {
            sb.append("**Emotion Distribution:**\n");
            emotions.forEach((e, c) -> {
                int pct = (c * 100) / total;
                sb.append("- ").append(e).append(": ").append(pct).append("%\n");
            });
        }

        sb.append("\n🎯 **Weekly Reflection:** Keep tracking your emotions to better understand your patterns!");

        return sb.toString();
    }

    private String generateKeywordContent(String keyword, int matchCount, Map<String, Integer> emotions) {
        StringBuilder sb = new StringBuilder();
        sb.append("🔍 **Keyword Analysis: \"").append(keyword).append("\"**\n\n");

        sb.append("Found **").append(matchCount).append(" entries** mentioning this keyword.\n\n");

        if (!emotions.isEmpty()) {
            sb.append("**Associated Emotions:**\n");
            emotions.forEach((e, c) -> sb.append("- ").append(getEmotionEmoji(e)).append(" ").append(e).append(": ")
                    .append(c).append("\n"));

            String dominant = emotions.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("NEUTRAL");

            sb.append("\n💭 When you write about \"").append(keyword).append("\", you tend to feel **").append(dominant)
                    .append("**.");
        }

        return sb.toString();
    }

    private String getEmotionEmoji(String emotion) {
        return switch (emotion) {
            case "HAPPY" -> "😊";
            case "SAD" -> "😢";
            case "ANGRY" -> "😠";
            case "ANXIOUS" -> "😰";
            case "CALM" -> "😌";
            default -> "😐";
        };
    }

    private String getInsightForEmotion(String emotion) {
        return switch (emotion) {
            case "HAPPY" -> "Great day! These positive moments are worth remembering.";
            case "SAD" -> "It's okay to have tough days. Consider what brought comfort.";
            case "ANGRY" -> "Frustration is valid. What helped you process these feelings?";
            case "ANXIOUS" -> "Anxiety can be challenging. Did any coping strategies help?";
            case "CALM" -> "Peaceful days are precious. What contributed to this balance?";
            default -> "A balanced day. Continue reflecting on your emotions.";
        };
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
