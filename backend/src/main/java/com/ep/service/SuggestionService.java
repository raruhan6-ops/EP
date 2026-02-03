package com.ep.service;

import com.ep.dto.ApiResponse;
import com.ep.entity.DiaryEmotionResult;
import com.ep.entity.SuggestionTemplate;
import com.ep.entity.UserSuggestion;
import com.ep.repository.DiaryEmotionResultMapper;
import com.ep.repository.SuggestionTemplateMapper;
import com.ep.repository.UserSuggestionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Suggestion Service
 * Implements AI-SUG-001 through AI-SUG-003
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestionService {

        private final SuggestionTemplateMapper templateMapper;
        private final UserSuggestionMapper userSuggestionMapper;
        private final DiaryEmotionResultMapper emotionResultMapper;

        // Default templates when DB is empty
        private static final Map<String, List<Template>> DEFAULT_TEMPLATES = new LinkedHashMap<>();

        static {
                DEFAULT_TEMPLATES.put("SAD", List.of(
                                new Template("COMFORT",
                                                "It's okay to feel sad sometimes. Remember, this feeling will pass.",
                                                "难过是正常的情绪，记住，这种感觉会过去的。"),
                                new Template("ACTION", "Try taking a short walk or listening to your favorite music.",
                                                "试着出去散散步，或者听听你喜欢的音乐。"),
                                new Template("REFLECTION", "What small thing could bring you a moment of peace today?",
                                                "今天有什么小事能给你带来片刻的平静？")));
                DEFAULT_TEMPLATES.put("ANGRY", List.of(
                                new Template("COMFORT", "Your feelings are valid. Take a moment to breathe.",
                                                "你的感受是合理的。花一点时间深呼吸吧。"),
                                new Template("ACTION", "Try counting to 10 slowly, or step away for a few minutes.",
                                                "试着慢慢数到10，或者离开一会儿。"),
                                new Template("REFLECTION",
                                                "What triggered this feeling? Understanding can help process it.",
                                                "是什么触发了这种感觉？理解它可以帮助你处理它。")));
                DEFAULT_TEMPLATES.put("ANXIOUS", List.of(
                                new Template("COMFORT",
                                                "Anxiety is tough, but you've handled difficult moments before.",
                                                "焦虑很难受，但你以前也克服过困难的时刻。"),
                                new Template("ACTION", "Try the 4-7-8 breathing: inhale 4s, hold 7s, exhale 8s.",
                                                "试试4-7-8呼吸法：吸气4秒，屏息7秒，呼气8秒。"),
                                new Template("REFLECTION", "What's one thing within your control right now?",
                                                "现在有什么事情是你可以控制的？")));
                DEFAULT_TEMPLATES.put("HAPPY", List.of(
                                new Template("COMFORT", "Wonderful! Cherish this positive moment.", "太棒了！珍惜这个美好的时刻。"),
                                new Template("ACTION", "Share your joy with someone you care about.", "和你在乎的人分享你的快乐。"),
                                new Template("REFLECTION",
                                                "What contributed to this happiness? Remember it for harder days.",
                                                "是什么带来了这份快乐？记住它，以备不时之需。")));
                DEFAULT_TEMPLATES.put("CALM", List.of(
                                new Template("COMFORT", "Peaceful moments are precious. Enjoy this balance.",
                                                "平静的时刻是珍贵的。享受这份平衡。"),
                                new Template("ACTION", "This is a great time for reflection or planning.",
                                                "这是反思或计划的好时机。"),
                                new Template("REFLECTION", "What practices help you maintain this sense of calm?",
                                                "什么方法帮助你保持这种平静感？")));
                DEFAULT_TEMPLATES.put("NEUTRAL", List.of(
                                new Template("COMFORT", "Neutral days are perfectly fine. Balance is healthy.",
                                                "平淡的日子也很好。平衡是健康的。"),
                                new Template("ACTION", "Maybe try something new today to add some color.",
                                                "也许今天可以尝试一些新事物。"),
                                new Template("REFLECTION", "Is there something you'd like to feel more of?",
                                                "有什么是你想要更多感受的吗？")));
        }

        /**
         * Generate suggestions for a diary entry based on detected emotion
         */
        public List<UserSuggestion> generateSuggestions(Long diaryId, Long userId) {
                // Get the emotion analysis result
                DiaryEmotionResult analysis = emotionResultMapper.findLatestByDiaryId(diaryId);
                String emotionLabel = analysis != null ? analysis.getEmotionLabel() : "NEUTRAL";

                // Get templates from DB or defaults
                List<SuggestionTemplate> templates = templateMapper.findByEmotionLabel(emotionLabel, 3);

                List<UserSuggestion> suggestions = new ArrayList<>();

                if (templates != null && !templates.isEmpty()) {
                        // Use DB templates
                        for (SuggestionTemplate template : templates) {
                                UserSuggestion suggestion = new UserSuggestion();
                                suggestion.setUserId(userId);
                                suggestion.setDiaryId(diaryId);
                                suggestion.setTemplateId(template.getId());
                                suggestion.setEmotionLabel(emotionLabel);
                                suggestion.setSuggestionType(template.getSuggestionType());
                                suggestion.setContent(template.getContentEn()); // Default to English
                                suggestion.setCreatedAt(LocalDateTime.now());
                                userSuggestionMapper.insert(suggestion);
                                suggestions.add(suggestion);
                        }
                } else {
                        // Use default templates
                        List<Template> defaults = DEFAULT_TEMPLATES.getOrDefault(emotionLabel,
                                        DEFAULT_TEMPLATES.get("NEUTRAL"));
                        for (Template t : defaults) {
                                UserSuggestion suggestion = new UserSuggestion();
                                suggestion.setUserId(userId);
                                suggestion.setDiaryId(diaryId);
                                suggestion.setEmotionLabel(emotionLabel);
                                suggestion.setSuggestionType(t.type());
                                suggestion.setContent(t.contentEn());
                                suggestion.setCreatedAt(LocalDateTime.now());
                                userSuggestionMapper.insert(suggestion);
                                suggestions.add(suggestion);
                        }
                }

                return suggestions;
        }

        /**
         * Get suggestions for a diary
         */
        public List<UserSuggestion> getSuggestions(Long diaryId) {
                return userSuggestionMapper.findByDiaryId(diaryId);
        }

        /**
         * AI-SUG-003: Record user feedback
         */
        public ApiResponse<Void> recordFeedback(Long suggestionId, Long userId, int feedback) {
                UserSuggestion suggestion = userSuggestionMapper.selectById(suggestionId);

                if (suggestion == null || !suggestion.getUserId().equals(userId)) {
                        return ApiResponse.error("SUGGESTION_001", "Suggestion not found");
                }

                suggestion.setFeedback(feedback);
                suggestion.setFeedbackAt(LocalDateTime.now());
                userSuggestionMapper.updateById(suggestion);

                return ApiResponse.success(null);
        }

        private record Template(String type, String contentEn, String contentZh) {
        }
}
