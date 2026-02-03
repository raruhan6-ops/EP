<template>
  <div class="reports-view">
    <header class="reports-header">
      <h1>📈 {{ t('reports.title') }}</h1>
      <p>{{ t('reports.subtitle') }}</p>
    </header>

    <div class="report-actions">
      <button @click="generateDaily" :disabled="generating">
        {{ generating ? t('reports.generating') : `📅 ${t('reports.generateDaily')}` }}
      </button>
      <button @click="generateWeekly" :disabled="generating">
        📊 {{ t('reports.generateWeekly') }}
      </button>
    </div>

    <div class="reports-list">
      <div v-if="loading" class="loading">{{ t('common.loading') }}</div>
      
      <div v-else-if="!reports.length" class="empty">
        {{ t('reports.noReports') }}
      </div>

      <div v-for="report in reports" :key="report.id" class="report-card">
        <div class="report-header">
          <span class="report-type">{{ report.reportType }}</span>
          <span class="report-date">{{ formatDate(report.reportDate || report.periodEnd) }}</span>
        </div>
        <div class="report-content" v-html="formatContent(report.reportContent)"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { analyticsApi } from '../api/analytics'

const { t } = useI18n()
const reports = ref([])
const loading = ref(false)
const generating = ref(false)

async function loadReports() {
  loading.value = true
  try {
    const result = await analyticsApi.getReports()
    if (result.success) {
      reports.value = result.data || []
    }
  } finally {
    loading.value = false
  }
}

async function generateDaily() {
  generating.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const result = await analyticsApi.generateDailyReport(today)
    if (result.success && result.data) {
      reports.value.unshift(result.data)
    }
  } finally {
    generating.value = false
  }
}

async function generateWeekly() {
  generating.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const result = await analyticsApi.generateWeeklyReport(today)
    if (result.success && result.data) {
      reports.value.unshift(result.data)
    }
  } finally {
    generating.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric'
  })
}

function formatContent(content) {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

onMounted(() => {
  loadReports()
})
</script>

<style scoped>
.reports-view {
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.reports-header {
  margin-bottom: 30px;
}

.reports-header h1 {
  color: #fff;
  font-size: 2rem;
  margin-bottom: 5px;
}

.reports-header p {
  color: rgba(255, 255, 255, 0.6);
}

.report-actions {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.report-actions button {
  padding: 12px 24px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: transform 0.2s;
}

.report-actions button:hover:not(:disabled) {
  transform: translateY(-2px);
}

.report-actions button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.reports-list {
  display: grid;
  gap: 20px;
}

.report-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.report-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.report-type {
  background: rgba(108, 92, 231, 0.3);
  color: #a29bfe;
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 0.8rem;
  text-transform: uppercase;
}

.report-date {
  color: rgba(255, 255, 255, 0.5);
}

.report-content {
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.7;
}

.loading, .empty {
  text-align: center;
  color: rgba(255, 255, 255, 0.5);
  padding: 60px;
}
</style>
