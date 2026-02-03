package com.ep.controller;

import com.ep.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    @GetMapping("/emotion/stream")
    public ApiResponse<List<Map<String, Object>>> getEmotionStream(
            @RequestParam(defaultValue = "24h") String range) {
        // Mock data for public visualization
        List<Map<String, Object>> stream = new ArrayList<>();
        String[] emotions = { "HAPPY", "SAD", "CALM", "ANXIOUS", "ANGRY", "NEUTRAL" };
        Random random = new Random();

        for (int i = 0; i < 50; i++) {
            Map<String, Object> particle = new HashMap<>();
            particle.put("emotion", emotions[random.nextInt(emotions.length)]);
            particle.put("timestamp", System.currentTimeMillis() - random.nextInt(86400000));
            particle.put("count", random.nextInt(20) + 5);
            stream.add(particle);
        }

        return ApiResponse.success(stream);
    }

    @GetMapping("/emotion/buckets")
    public ApiResponse<List<Map<String, Object>>> getEmotionBuckets(
            @RequestParam(defaultValue = "hour") String bucket,
            @RequestParam(defaultValue = "7d") String range) {
        // Mock aggregated data
        List<Map<String, Object>> buckets = new ArrayList<>();
        String[] emotions = { "HAPPY", "SAD", "CALM", "ANXIOUS", "ANGRY", "NEUTRAL" };
        Random random = new Random();

        for (int i = 0; i < 24; i++) {
            for (String emotion : emotions) {
                Map<String, Object> data = new HashMap<>();
                data.put("bucketStart", System.currentTimeMillis() - (i * 3600000L));
                data.put("emotion", emotion);
                data.put("count", random.nextInt(30) + 5);
                buckets.add(data);
            }
        }

        return ApiResponse.success(buckets);
    }
}
