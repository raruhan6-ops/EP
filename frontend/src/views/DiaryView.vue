<template>
  <div class="diary-view">
    <header class="diary-header">
      <h1>📝 {{ t('diary.title') }}</h1>
      <button class="btn-new" @click="showEditor = true">+ {{ t('diary.newEntry') }}</button>
    </header>

    <!-- Editor Modal -->
    <div v-if="showEditor" class="modal-overlay" @click.self="closeEditor">
      <div class="editor-modal">
        <div class="modal-header">
          <h2>{{ editingId ? t('diary.editEntry') : t('diary.newEntry') }}</h2>
          <button class="btn-close" @click="closeEditor">×</button>
        </div>
        
        <form @submit.prevent="saveEntry">
          <div class="form-group">
            <label>{{ t('diary.entryTitle') }}</label>
            <input v-model="form.title" type="text" :placeholder="t('diary.titlePlaceholder')" />
          </div>
          
          <div class="form-group">
            <label>{{ t('diary.emotionLabel') }}</label>
            <div class="emotion-picker">
              <button
                v-for="(info, key) in EMOTIONS"
                :key="key"
                type="button"
                class="emotion-option"
                :class="{ selected: form.emotionTags.includes(key) }"
                :style="{ borderColor: form.emotionTags.includes(key) ? info.color : 'transparent' }"
                @click="toggleEmotion(key)"
              >
                {{ info.emoji }} {{ t(`emotions.${key.toLowerCase()}`) }}
              </button>
            </div>
          </div>
          
          <div class="form-group">
            <label>{{ t('diary.content') }}</label>
            <textarea
              v-model="form.content"
              rows="8"
              :placeholder="t('diary.contentPlaceholder')"
            ></textarea>
          </div>
          
          <div class="form-group">
            <label>
              <input type="checkbox" v-model="form.isDraft" />
              {{ t('diary.saveAsDraft') }}
            </label>
          </div>
          
          <div class="modal-actions">
            <button type="button" class="btn-secondary" @click="closeEditor">{{ t('common.cancel') }}</button>
            <button type="submit" class="btn-primary" :disabled="saving">
              {{ saving ? t('diary.saving') : t('diary.saveEntry') }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Diary List -->
    <div class="diary-list">
      <div v-if="diaryStore.loading" class="loading">{{ t('common.loading') }}</div>
      
      <div v-else-if="!diaryStore.diaries.length" class="empty-state">
        <p>📔 {{ t('diary.emptyState') }}</p>
        <p>{{ t('diary.emptyHint') }}</p>
      </div>
      
      <div
        v-else
        v-for="diary in diaryStore.diaries"
        :key="diary.id"
        class="diary-card"
      >
        <div class="card-header">
          <span class="date">{{ formatDate(diary.createdAt) }}</span>
          <span v-if="diary.isDraft" class="draft-badge">{{ t('diary.draft') }}</span>
        </div>
        <h3>{{ diary.title || t('diary.untitled') }}</h3>
        <p class="content-preview">{{ truncate(diary.content, 150) }}</p>
        <div class="card-footer">
          <div class="emotion-tags">
            <span
              v-for="tag in parseEmotionTags(diary.emotionTags)"
              :key="tag"
              class="tag"
              :style="{ backgroundColor: getEmotionColor(tag) }"
            >
              {{ getEmotionEmoji(tag) }}
            </span>
          </div>
          <div class="actions">
            <button @click="editEntry(diary)">✏️</button>
            <button @click="deleteEntry(diary.id)">🗑️</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useDiaryStore } from '../stores/diary'
import { useEmotionStore, EMOTIONS } from '../stores/emotion'
import { offlineSync } from '../utils/offline-sync'

const { t } = useI18n()
const diaryStore = useDiaryStore()
const emotionStore = useEmotionStore()

const showEditor = ref(false)
const editingId = ref(null)
const saving = ref(false)
const draftRestored = ref(false)

const form = reactive({
  title: '',
  content: '',
  emotionTags: [],
  isDraft: false
})

// Auto-save draft watcher
watch(form, (newVal) => {
  if (!editingId.value && (newVal.title || newVal.content || newVal.emotionTags.length > 0)) {
     offlineSync.saveDraft(newVal.content, newVal.title, newVal.emotionTags)
  }
}, { deep: true })

function loadDraft() {
  const draft = offlineSync.getDraft()
  if (draft && !editingId.value) {
    if (confirm(t('diary.restoreDraft'))) {
        form.title = draft.title || ''
        form.content = draft.content || ''
        form.emotionTags = draft.tags || []
        form.isDraft = true // Usually drafts are drafts
        draftRestored.value = true
        showEditor.value = true
    } else {
        offlineSync.clearDraft()
    }
  }
}

function toggleEmotion(emotion) {
  const index = form.emotionTags.indexOf(emotion)
  if (index === -1) {
    form.emotionTags.push(emotion)
  } else {
    form.emotionTags.splice(index, 1)
  }
}

function resetForm() {
  form.title = ''
  form.content = ''
  form.emotionTags = []
  form.isDraft = false
  editingId.value = null
  draftRestored.value = false
}

function closeEditor() {
  showEditor.value = false
  // We don't clear draft here because user might have just closed by accident
  // But if they submitted, we clear (in saveEntry)
  if (!editingId.value) resetForm() 
}

function editEntry(diary) {
  editingId.value = diary.id
  form.title = diary.title || ''
  form.content = diary.content || ''
  form.emotionTags = parseEmotionTags(diary.emotionTags)
  form.isDraft = diary.isDraft
  showEditor.value = true
}

async function saveEntry() {
  saving.value = true
  try {
    const data = {
      title: form.title,
      content: form.content,
      emotionTags: JSON.stringify(form.emotionTags),
      isDraft: form.isDraft ? 1 : 0,
      recordType: 2
    }
    
    if (editingId.value) {
      await diaryStore.updateDiary(editingId.value, data)
    } else {
      await diaryStore.createDiary(data)
      // Clear local draft only on successful create
      offlineSync.clearDraft()
    }
    closeEditor()
  } finally {
    saving.value = false
  }
}

async function deleteEntry(id) {
  if (confirm(t('diary.deleteConfirm'))) {
    await diaryStore.deleteDiary(id)
  }
}

function formatDate(dateStr) {
  const date = new Date(dateStr)
  return date.toLocaleDateString('en-US', {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
    year: 'numeric'
  })
}

function truncate(text, length) {
  if (!text) return ''
  return text.length > length ? text.slice(0, length) + '...' : text
}

function parseEmotionTags(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) return tags
  try {
    return JSON.parse(tags)
  } catch {
    return []
  }
}

function getEmotionColor(tag) {
  return emotionStore.getEmotionColor(tag)
}

function getEmotionEmoji(tag) {
  return emotionStore.getEmotionEmoji(tag)
}

onMounted(() => {
  diaryStore.fetchDiaries()
  // Check for draft slightly later to avoid conflicts with mount
  setTimeout(loadDraft, 500)
})
</script>

<style scoped>
.diary-view {
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.diary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.diary-header h1 {
  color: #fff;
  font-size: 2rem;
}

.btn-new {
  padding: 12px 24px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s;
}

.btn-new:hover {
  transform: translateY(-2px);
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  padding: 20px;
}

.editor-modal {
  background: #1a1a2e;
  border-radius: 20px;
  padding: 30px;
  width: 100%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.modal-header h2 {
  color: #fff;
  margin: 0;
}

.btn-close {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  font-size: 1.5rem;
  cursor: pointer;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 8px;
}

.form-group input[type="text"],
.form-group textarea {
  width: 100%;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  color: #fff;
  font-size: 1rem;
  resize: vertical;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #6c5ce7;
}

.emotion-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.emotion-option {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid transparent;
  border-radius: 20px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.emotion-option.selected {
  background: rgba(255, 255, 255, 0.2);
}

.modal-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
}

.btn-secondary {
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
}

.btn-primary {
  padding: 12px 24px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
}

.diary-list {
  display: grid;
  gap: 20px;
}

.diary-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.date {
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.85rem;
}

.draft-badge {
  background: rgba(255, 193, 7, 0.2);
  color: #ffc107;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 0.75rem;
}

.diary-card h3 {
  color: #fff;
  margin-bottom: 10px;
}

.content-preview {
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.6;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
}

.emotion-tags {
  display: flex;
  gap: 8px;
}

.tag {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.9rem;
}

.actions button {
  background: none;
  border: none;
  font-size: 1rem;
  cursor: pointer;
  padding: 4px 8px;
  opacity: 0.6;
  transition: opacity 0.2s;
}

.actions button:hover {
  opacity: 1;
}

.loading, .empty-state {
  text-align: center;
  color: rgba(255, 255, 255, 0.5);
  padding: 60px 20px;
}

.empty-state p:first-child {
  font-size: 1.5rem;
  margin-bottom: 10px;
}
</style>
