<template>
  <div class="diary-detail" v-if="diary">
    <header class="detail-header">
      <button @click="$router.back()" class="btn-back">← {{ t('common.back') }}</button>
      <div class="actions">
        <button @click="editEntry">✏️ {{ t('common.edit') }}</button>
        <button @click="deleteEntry" class="btn-delete">🗑️ {{ t('common.delete') }}</button>
      </div>
    </header>

    <article class="diary-content">
      <div class="meta">
        <span class="date">{{ formatDate(diary.createdAt) }}</span>
        <span v-if="diary.isDraft" class="draft-badge">{{ t('diary.draft') }}</span>
      </div>
      
      <h1>{{ diary.title || t('diary.untitled') }}</h1>
      
      <div class="emotion-tags" v-if="emotionTags.length">
        <span
          v-for="tag in emotionTags"
          :key="tag"
          class="tag"
          :style="{ backgroundColor: getEmotionColor(tag) }"
        >
          {{ getEmotionEmoji(tag) }} {{ t(`emotions.${tag.toLowerCase()}`) }}
        </span>
      </div>
      
      <div class="content">{{ diary.content }}</div>
    </article>

    <!-- AI Analysis Section -->
    <section v-if="analysis" class="analysis-section">
      <h2>🤖 {{ t('analysis.title') }}</h2>
      
      <div class="analysis-grid">
        <div class="metric">
          <span class="label">{{ t('analysis.detectedEmotion') }}</span>
          <span class="value">{{ analysis.emotionLabel || '--' }}</span>
        </div>
        
        <div class="metric">
          <span class="label">{{ t('analysis.confidence') }}</span>
          <span class="value">{{ analysis.confidence ? (analysis.confidence * 100).toFixed(0) + '%' : '--' }}</span>
        </div>
      </div>
      
      <div v-if="analysis.keywords?.length" class="keywords">
        <span class="label">{{ t('analysis.keywords') }}</span>
        <div class="keyword-list">
          <span v-for="kw in analysis.keywords" :key="kw" class="keyword">{{ kw }}</span>
        </div>
      </div>
    </section>

    <!-- Suggestions Section -->
    <section v-if="suggestions.length" class="suggestions-section">
      <h2>💡 {{ t('analysis.suggestions') }}</h2>
      
      <div v-for="suggestion in suggestions" :key="suggestion.id" class="suggestion-card">
        <p>{{ suggestion.content }}</p>
        <div class="feedback-btns">
          <button @click="giveFeedback(suggestion.id, 1)" :class="{ active: suggestion.feedback === 1 }">
            👍 {{ t('analysis.helpful') }}
          </button>
          <button @click="giveFeedback(suggestion.id, 0)" :class="{ active: suggestion.feedback === 0 }">
            👎 {{ t('analysis.notHelpful') }}
          </button>
        </div>
      </div>
    </section>
  </div>

  <div v-else class="loading">{{ t('common.loading') }}</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useDiaryStore } from '../stores/diary'
import { useEmotionStore } from '../stores/emotion'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const diaryStore = useDiaryStore()
const emotionStore = useEmotionStore()

const diary = ref(null)
const analysis = ref(null)
const suggestions = ref([])

const emotionTags = computed(() => {
  if (!diary.value?.emotionTags) return []
  if (Array.isArray(diary.value.emotionTags)) return diary.value.emotionTags
  try {
    return JSON.parse(diary.value.emotionTags)
  } catch {
    return []
  }
})

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric'
  })
}

function getEmotionColor(tag) {
  return emotionStore.getEmotionColor(tag)
}

function getEmotionEmoji(tag) {
  return emotionStore.getEmotionEmoji(tag)
}

async function loadDiary() {
  const id = route.params.id
  const result = await diaryStore.getDiary(id)
  if (result?.success) {
    diary.value = result.data
    analysis.value = result.data.analysis || null
  }
}

function editEntry() {
  router.push('/diary')
}

async function deleteEntry() {
  if (confirm(t('diary.deleteConfirm'))) {
    await diaryStore.deleteDiary(diary.value.id)
    router.push('/diary')
  }
}

function giveFeedback(suggestionId, value) {
  const suggestion = suggestions.value.find(s => s.id === suggestionId)
  if (suggestion) {
    suggestion.feedback = value
  }
}

onMounted(() => {
  loadDiary()
})
</script>

<style scoped>
.diary-detail {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.btn-back {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.7);
  font-size: 1rem;
  cursor: pointer;
}

.actions button {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  margin-left: 10px;
}

.btn-delete {
  color: #ff6b6b !important;
}

.diary-content {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 24px;
}

.meta {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.date {
  color: rgba(255, 255, 255, 0.5);
}

.draft-badge {
  background: rgba(255, 193, 7, 0.2);
  color: #ffc107;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 0.75rem;
}

.diary-content h1 {
  color: #fff;
  font-size: 1.8rem;
  margin-bottom: 16px;
}

.emotion-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.tag {
  padding: 6px 14px;
  border-radius: 16px;
  color: #fff;
  font-size: 0.9rem;
}

.content {
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.8;
  white-space: pre-wrap;
}

.analysis-section, .suggestions-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.analysis-section h2, .suggestions-section h2 {
  color: #fff;
  margin-bottom: 20px;
}

.analysis-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.metric {
  background: rgba(255, 255, 255, 0.05);
  padding: 16px;
  border-radius: 12px;
}

.metric .label {
  display: block;
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.85rem;
  margin-bottom: 8px;
}

.metric .value {
  color: #fff;
  font-size: 1.2rem;
  font-weight: 600;
}

.keywords {
  margin-top: 20px;
}

.keywords .label {
  color: rgba(255, 255, 255, 0.5);
  display: block;
  margin-bottom: 10px;
}

.keyword-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.keyword {
  background: rgba(108, 92, 231, 0.3);
  color: #a29bfe;
  padding: 6px 14px;
  border-radius: 12px;
  font-size: 0.9rem;
}

.suggestion-card {
  background: rgba(255, 255, 255, 0.05);
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 12px;
}

.suggestion-card p {
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 12px;
}

.feedback-btns {
  display: flex;
  gap: 10px;
}

.feedback-btns button {
  padding: 6px 14px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
}

.feedback-btns button.active {
  background: rgba(108, 92, 231, 0.3);
  color: #a29bfe;
}

.loading {
  text-align: center;
  padding: 100px;
  color: rgba(255, 255, 255, 0.5);
}
</style>
