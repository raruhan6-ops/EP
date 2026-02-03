package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.entity.EmotionReport;
import com.ep.entity.User;
import com.ep.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * AI-REP-101: Generate daily report
     */
    @PostMapping("/daily")
    public ApiResponse<Map<String, Object>> generateDailyReport(
            @AuthenticationPrincipal User user,
            @RequestParam String date) {

        EmotionReport report = reportService.generateDailyReport(user.getId(), LocalDate.parse(date));
        return ApiResponse.success(toResponse(report));
    }

    /**
     * AI-REP-102: Generate weekly report
     */
    @PostMapping("/weekly")
    public ApiResponse<Map<String, Object>> generateWeeklyReport(
            @AuthenticationPrincipal User user,
            @RequestParam String endDate) {

        EmotionReport report = reportService.generateWeeklyReport(user.getId(), LocalDate.parse(endDate));
        return ApiResponse.success(toResponse(report));
    }

    /**
     * AI-REP-202: Generate keyword report
     */
    @PostMapping("/keyword")
    public ApiResponse<Map<String, Object>> generateKeywordReport(
            @AuthenticationPrincipal User user,
            @RequestParam String keyword) {

        EmotionReport report = reportService.generateKeywordReport(user.getId(), keyword);
        return ApiResponse.success(toResponse(report));
    }

    /**
     * Get list of generated reports
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listReports(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "10") int limit) {

        List<EmotionReport> reports = reportService.getRecentReports(user.getId(), limit);
        List<Map<String, Object>> responses = reports.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(responses);
    }

    private Map<String, Object> toResponse(EmotionReport report) {
        Map<String, Object> r = new HashMap<>();
        r.put("id", report.getId());
        r.put("reportType", report.getReportType());
        r.put("periodStart", report.getPeriodStart() != null ? report.getPeriodStart().toString() : null);
        r.put("periodEnd", report.getPeriodEnd() != null ? report.getPeriodEnd().toString() : null);
        r.put("reportContent", report.getReportContent());
        r.put("topEmotions", report.getTopEmotions());
        r.put("keywords", report.getKeywords());
        r.put("createdAt", report.getCreatedAt() != null ? report.getCreatedAt().toString() : null);
        return r;
    }
}
