package com.ep.service;

import com.ep.dto.ApiResponse;
import com.ep.entity.Treehole;
import com.ep.entity.TreeholeInteraction;
import com.ep.repository.TreeholeInteractionMapper;
import com.ep.repository.TreeholeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class TreeholeService {

    private final TreeholeMapper treeholeMapper;
    private final TreeholeInteractionMapper interactionMapper;

    // Basic content filter patterns
    private static final Pattern FILTER_PATTERN = Pattern.compile(
            "(porn|sex|nude|xxx|kill|suicide|harm)",
            Pattern.CASE_INSENSITIVE);

    /**
     * FUN-503: Post to treehole (anonymous)
     */
    public ApiResponse<Treehole> post(Long userId, String content, String emotionLabel) {
        // Content filtering
        if (content == null || content.trim().isEmpty()) {
            return ApiResponse.error("TREEHOLE_001", "Content cannot be empty");
        }

        if (content.length() > 500) {
            return ApiResponse.error("TREEHOLE_002", "Content too long (max 500 characters)");
        }

        if (FILTER_PATTERN.matcher(content).find()) {
            return ApiResponse.error("TREEHOLE_003", "Content contains inappropriate language");
        }

        Treehole treehole = new Treehole();
        treehole.setUserId(userId);
        treehole.setContent(content.trim());
        treehole.setEmotionLabel(emotionLabel != null ? emotionLabel : "NEUTRAL");
        treehole.setLikeCount(0);
        treehole.setVisible(1);
        treehole.setCreatedAt(LocalDateTime.now());

        treeholeMapper.insert(treehole);

        // Clear userId for privacy in response
        treehole.setUserId((Long) null);

        return ApiResponse.success(treehole);
    }

    /**
     * FUN-504: Like a post (one per user)
     */
    public ApiResponse<Integer> like(Long userId, Long treeholeId) {
        Treehole treehole = treeholeMapper.selectById(treeholeId);
        if (treehole == null || treehole.getVisible() == 0) {
            return ApiResponse.error("TREEHOLE_004", "Post not found");
        }

        // Check if already liked
        int hasLiked = interactionMapper.hasLiked(treeholeId, userId);
        if (hasLiked > 0) {
            return ApiResponse.error("TREEHOLE_005", "Already liked");
        }

        // Add like
        TreeholeInteraction interaction = new TreeholeInteraction();
        interaction.setTreeholeId(treeholeId);
        interaction.setUserId(userId);
        interaction.setInteractionType("LIKE");
        interaction.setCreatedAt(LocalDateTime.now());
        interactionMapper.insert(interaction);

        // Update count
        treehole.setLikeCount(treehole.getLikeCount() + 1);
        treeholeMapper.updateById(treehole);

        return ApiResponse.success(treehole.getLikeCount());
    }

    /**
     * Get recent posts
     */
    public List<Treehole> getRecent(int limit) {
        List<Treehole> posts = treeholeMapper.findRecent(limit);
        // Remove userId for privacy
        posts.forEach(p -> p.setUserId((Long) null));
        return posts;
    }

    /**
     * FUN-505: Get hot posts
     */
    public List<Treehole> getHot(int limit) {
        List<Treehole> posts = treeholeMapper.findHot(limit);
        posts.forEach(p -> p.setUserId((Long) null));
        return posts;
    }
}
