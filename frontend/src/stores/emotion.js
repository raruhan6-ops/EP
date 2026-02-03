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

    async function logQuickMood(emotionLabel, moodLevel = 3) {
        loading.value = true
        try {
            // API call would go here
            const log = {
                id: Date.now(),
                emotionLabel,
                moodLevel,
                createdAt: new Date().toISOString()
            }
            quickLogs.value.unshift(log)
            return { success: true, data: log }
        } finally {
            loading.value = false
        }
    }

    return {
        quickLogs,
        loading,
        getEmotionInfo,
        getEmotionColor,
        getEmotionEmoji,
        logQuickMood,
        EMOTIONS
    }
})
