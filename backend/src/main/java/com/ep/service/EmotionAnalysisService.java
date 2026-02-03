package com.ep.service;

import com.ep.entity.AiCallLog;
import com.ep.entity.Diary;
import com.ep.entity.DiaryEmotionResult;
import com.ep.integration.AliyunSentimentClient;
import com.ep.integration.AliyunSentimentClient.AnalysisResult;
import com.ep.repository.AiCallLogMapper;
import com.ep.repository.DiaryEmotionResultMapper;
import com.ep.repository.DiaryMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Emotion Analysis Service
 * Implements AI-ANA-001 through AI-ANA-004
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmotionAnalysisService {

    private final AliyunSentimentClient sentimentClient;
    private final DiaryMapper diaryMapper;
    private final DiaryEmotionResultMapper resultMapper;
    private final AiCallLogMapper callLogMapper;
    private final ObjectMapper objectMapper;

    private static final String PROVIDER = "ALIYUN";
    private static final String PROVIDER_VERSION = "alinlp-v2";

    /**
     * Trigger async analysis on diary save
     * AI-ANA-001: Automatically analyze new diary entries
     */
    @Async
    public void analyzeAsync(Long diaryId, Long userId) {
        try {
            analyze(diaryId, userId);
        } catch (Exception e) {
            log.error("Async analysis failed for diary {}: {}", diaryId, e.getMessage());
        }
    }

    /**
     * Synchronous analysis
     */
    public DiaryEmotionResult analyze(Long diaryId, Long userId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            log.warn("Diary {} not found for analysis", diaryId);
            return null;
        }

        // Create pending result
        DiaryEmotionResult result = new DiaryEmotionResult();
        result.setDiaryId(diaryId);
        result.setProvider(PROVIDER);
        result.setProviderVersion(PROVIDER_VERSION);
        result.setStatus("PENDING");
        result.setCreatedAt(LocalDateTime.now());
        resultMapper.insert(result);

        // Call AI service
        long startTime = System.currentTimeMillis();
        String status = "SUCCESS";
        String errorCode = null;

        try {
            AnalysisResult analysis = sentimentClient.analyze(diary.getContent());

            // AI-ANA-002: Persist results
            result.setStatus("SUCCESS");
            result.setEmotionLabel(analysis.getEmotionLabel());
            result.setSentimentScore(analysis.getSentimentScore());
            result.setConfidence(analysis.getConfidence());

            if (analysis.getKeywords() != null && !analysis.getKeywords().isEmpty()) {
                result.setKeywords(objectMapper.writeValueAsString(analysis.getKeywords()));
            }

            result.setAnalyzedAt(LocalDateTime.now());

        } catch (Exception e) {
            // AI-ANA-003: Handle failures
            log.error("Analysis failed for diary {}: {}", diaryId, e.getMessage());
            result.setStatus("FAILED");
            result.setErrorMessage(e.getMessage());
            status = "FAILED";
            errorCode = "ANALYSIS_ERROR";
        }

        long latency = System.currentTimeMillis() - startTime;

        // Update result
        resultMapper.updateById(result);

        // Log the call (no text stored - privacy)
        logAiCall(userId, diaryId, diary.getContent().length(), (int) latency, status, errorCode);

        return result;
    }

    /**
     * Get latest analysis for a diary
     */
    public DiaryEmotionResult getAnalysis(Long diaryId) {
        return resultMapper.findLatestByDiaryId(diaryId);
    }

    /**
     * Re-analyze a diary entry
     */
    public DiaryEmotionResult reanalyze(Long diaryId, Long userId) {
        return analyze(diaryId, userId);
    }

    /**
     * AI-ANA-004: Audit logging (no text stored)
     */
    private void logAiCall(Long userId, Long diaryId, int inputLength, int latencyMs,
            String status, String errorCode) {
        AiCallLog log = new AiCallLog();
        log.setUserId(userId);
        log.setDiaryId(diaryId);
        log.setProvider(PROVIDER);
        log.setAction("SENTIMENT_ANALYSIS");
        log.setInputLength(inputLength);
        log.setLatencyMs(latencyMs);
        log.setStatus(status);
        log.setErrorCode(errorCode);
        log.setCreatedAt(LocalDateTime.now());

        callLogMapper.insert(log);
    }
}
