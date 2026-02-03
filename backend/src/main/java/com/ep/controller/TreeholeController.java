package com.ep.controller;

import com.ep.dto.ApiResponse;
import com.ep.entity.Treehole;
import com.ep.entity.User;
import com.ep.service.TreeholeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/treehole")
@RequiredArgsConstructor
public class TreeholeController {

    private final TreeholeService treeholeService;

    /**
     * Get recent posts
     */
    @GetMapping
    public ApiResponse<List<Treehole>> getRecent(
            @RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.success(treeholeService.getRecent(limit));
    }

    /**
     * Get hot posts
     */
    @GetMapping("/hot")
    public ApiResponse<List<Treehole>> getHot(
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(treeholeService.getHot(limit));
    }

    /**
     * Post a new treehole (anonymous)
     */
    @PostMapping
    public ApiResponse<Treehole> post(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body) {

        String content = body.get("content");
        String emotionLabel = body.get("emotionLabel");

        return treeholeService.post(user.getId(), content, emotionLabel);
    }

    /**
     * Like a post
     */
    @PostMapping("/{id}/like")
    public ApiResponse<Integer> like(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return treeholeService.like(user.getId(), id);
    }
}
