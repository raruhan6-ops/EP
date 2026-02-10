import { defineStore } from 'pinia'
import { ref } from 'vue'

// Emotion constants - consistent with backend
export const EMOTIONS = {
    HAPPY: { label: 'Happy', color: '#FFD93D', emoji: '😊' },
    SAD: { label: 'Sad', color: '#74B9FF', emoji: '😢' },
    ANGRY: { label: 'Angry', color: '#FF6B6B', emoji: '😠' },
    ANXIOUS: { label: 'Anxious', color: '#A29BFE', emoji: '😰' },
    CALM: { label: 'Calm', color: '#55EFC4', emoji: '😌' },
    NEUTRAL: { label: 'Neutral', color: '#B2BEC3', emoji: '😐' },
    UNKNOWN: { label: 'Unknown', color: '#636E72', emoji: '❓' }
}

export const useEmotionStore = defineStore('emotion', () => {
    const quickLogs = ref([])
    const currentMood = ref(null)
    const loading = ref(false)

    function getEmotionInfo(label) {
        return EMOTIONS[label] || EMOTIONS.UNKNOWN
    }

    function getEmotionColor(label) {
        return getEmotionInfo(label).color
    }

    function getEmotionEmoji(label) {
        return getEmotionInfo(label).emoji
    }

    function setMood(emotion, level = 1) {
        currentMood.value = emotion
    }

    // This action can be used by other components to log mood directly
    async function logQuickMood(emotionLabel, moodLevel = 3) {
        loading.value = true
        try {
            // Using axios directly or a request utility
            // Assuming we use the request utility implicitly or import it
            // For now, let's keep it compatible with component usage
            // But ideally we should use the API client

            // Note: The DesktopSprite uses offlineSync which handles the API call
            // So we just update local state here
            const log = {
                id: Date.now(),
                emotionLabel,
                moodLevel,
                createdAt: new Date().toISOString()
            }
            quickLogs.value.unshift(log)
            currentMood.value = emotionLabel
            return { success: true, data: log }
        } finally {
            loading.value = false
        }
    }

    return {
        quickLogs,
        currentMood,
        loading,
        getEmotionInfo,
        getEmotionColor,
        getEmotionEmoji,
        setMood,
        logQuickMood,
        EMOTIONS
    }
})
