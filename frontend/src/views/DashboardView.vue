<template>
  <div class="dashboard">
    <header class="dashboard-header">
      <h1>📊 {{ t('dashboard.title') }}</h1>
      <p>{{ t('dashboard.subtitle') }}</p>
    </header>

    <div class="dashboard-grid">
      <!-- Quick Mood -->
      <section class="card quick-mood">
        <h2>{{ t('dashboard.howFeeling') }}</h2>
        <div class="emotion-buttons">
          <button
            v-for="(info, key) in EMOTIONS"
            :key="key"
            class="emotion-btn"
            :class="{ logging: loggingMood === key }"
            :style="{ backgroundColor: info.color }"
            @click="logMood(key)"
            :title="t(`emotions.${key.toLowerCase()}`)"
            :disabled="loggingMood !== null"
          >
            {{ info.emoji }}
          </button>
        </div>
        <p v-if="moodLogged" class="mood-feedback">✓ {{ t('common.success') }}</p>
      </section>

      <!-- Trend Chart -->
      <section class="card trend-chart">
        <h2>{{ t('dashboard.trendChart') }}</h2>
        <div ref="trendChartRef" class="chart-container"></div>
      </section>

      <!-- Calendar Heatmap -->
      <section class="card heatmap">
        <h2>{{ t('dashboard.heatmap') }}</h2>
        <div ref="heatmapRef" class="chart-container"></div>
      </section>

      <!-- Distribution -->
      <section class="card distribution">
        <h2>{{ t('dashboard.distribution') }}</h2>
        <div ref="pieChartRef" class="chart-container"></div>
      </section>

      <!-- Recent Entries -->
      <section class="card recent-entries">
        <h2>{{ t('dashboard.recentEntries') }}</h2>
        <div class="entries-list">
          <div v-if="diaryStore.loading" class="loading">{{ t('common.loading') }}</div>
          <div v-else-if="!diaryStore.diaries.length" class="empty">
            {{ t('dashboard.noEntries') }}
          </div>
          <div
            v-else
            v-for="diary in diaryStore.diaries.slice(0, 5)"
            :key="diary.id"
            class="entry-item"
            @click="$router.push(`/diary/${diary.id}`)"
          >
            <span class="entry-date">{{ formatDate(diary.createdAt) }}</span>
            <span class="entry-title">{{ diary.title || t('diary.untitled') }}</span>
          </div>
        </div>
        <router-link to="/diary" class="view-all">{{ t('dashboard.viewAll') }} →</router-link>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import * as echarts from 'echarts'
import { useDiaryStore } from '../stores/diary'
import { useEmotionStore, EMOTIONS } from '../stores/emotion'
import { analyticsApi } from '../api/analytics'

const { t } = useI18n()
const diaryStore = useDiaryStore()
const emotionStore = useEmotionStore()

const trendChartRef = ref(null)
const heatmapRef = ref(null)
const pieChartRef = ref(null)

const loggingMood = ref(null)
const moodLogged = ref(false)

let trendChart = null
let heatmapChart = null
let pieChart = null

async function logMood(emotion) {
  loggingMood.value = emotion
  moodLogged.value = false
  
  try {
    await emotionStore.logQuickMood(emotion)
    moodLogged.value = true
    setTimeout(() => { moodLogged.value = false }, 2000)
  } finally {
    loggingMood.value = null
  }
}

function formatDate(dateStr) {
  const date = new Date(dateStr)
  return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' })
}

async function loadAnalytics() {
  try {
    // Load trend data
    const trendData = await analyticsApi.getTrend('7d')
    if (trendData.success && trendChart) {
      const points = trendData.data || []
      trendChart.setOption({
        xAxis: {
          data: points.map(p => p.date?.substring(5) || '')
        },
        series: [{
          data: points.map(p => p.score?.toFixed(1) || 0)
        }]
      })
    }

    // Load distribution data
    const distData = await analyticsApi.getDistribution('30d')
    if (distData.success && pieChart) {
      const dist = distData.data?.distribution || {}
      const pieData = Object.entries(dist).map(([key, value]) => ({
        value,
        name: t(`emotions.${key.toLowerCase()}`),
        itemStyle: { color: EMOTIONS[key]?.color || '#636E72' }
      }))
      if (pieData.length) {
        pieChart.setOption({
          series: [{ data: pieData }]
        })
      }

      // Load heatmap from distribution
      const heatmapData = distData.data?.heatmap
      if (heatmapData && heatmapChart) {
        const data = []
        heatmapData.forEach((week, weekIdx) => {
          week.forEach((value, dayIdx) => {
            data.push([weekIdx, dayIdx, value])
          })
        })
        heatmapChart.setOption({
          series: [{ data }]
        })
      }
    }
  } catch (e) {
    console.error('Failed to load analytics:', e)
  }
}

function initCharts() {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: [],
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' }
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: 5,
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } }
      },
      series: [{
        data: [],
        type: 'line',
        smooth: true,
        lineStyle: { color: '#6c5ce7', width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(108, 92, 231, 0.4)' },
            { offset: 1, color: 'rgba(108, 92, 231, 0)' }
          ])
        },
        itemStyle: { color: '#6c5ce7' }
      }]
    })
  }

  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#1a1a2e', borderWidth: 2 },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#fff' }
        },
        data: []
      }]
    })
  }

  if (heatmapRef.value) {
    heatmapChart = echarts.init(heatmapRef.value)
    const days = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']
    const weeks = Array.from({ length: 12 }, (_, i) => `W${i + 1}`)
    heatmapChart.setOption({
      tooltip: { position: 'top' },
      grid: { height: '60%', top: '10%' },
      xAxis: {
        type: 'category',
        data: weeks,
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)', fontSize: 10 }
      },
      yAxis: {
        type: 'category',
        data: days,
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' }
      },
      visualMap: {
        min: 0,
        max: 5,
        show: false,
        inRange: { color: ['#2d3436', '#6c5ce7'] }
      },
      series: [{
        type: 'heatmap',
        data: [],
        label: { show: false },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }]
    })
  }
}

function handleResize() {
  trendChart?.resize()
  heatmapChart?.resize()
  pieChart?.resize()
}

onMounted(async () => {
  diaryStore.fetchDiaries()
  initCharts()
  await loadAnalytics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  heatmapChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.dashboard-header {
  margin-bottom: 30px;
}

.dashboard-header h1 {
  color: #fff;
  font-size: 2rem;
  margin-bottom: 5px;
}

.dashboard-header p {
  color: rgba(255, 255, 255, 0.6);
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.card h2 {
  color: #fff;
  font-size: 1.1rem;
  margin-bottom: 20px;
}

.quick-mood {
  grid-column: span 2;
}

.emotion-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.emotion-btn {
  width: 60px;
  height: 60px;
  border: none;
  border-radius: 16px;
  font-size: 1.8rem;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.emotion-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.emotion-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.emotion-btn.logging {
  animation: pulse 0.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.mood-feedback {
  margin-top: 12px;
  color: #55EFC4;
  font-size: 0.9rem;
}

.chart-container {
  height: 200px;
}

.entries-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.entry-item {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.entry-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.entry-date {
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.85rem;
}

.entry-title {
  color: #fff;
}

.view-all {
  display: block;
  margin-top: 15px;
  color: #a29bfe;
  text-decoration: none;
  font-size: 0.9rem;
}

.view-all:hover {
  text-decoration: underline;
}

.loading, .empty {
  color: rgba(255, 255, 255, 0.5);
  text-align: center;
  padding: 20px;
}

@media (max-width: 768px) {
  .quick-mood {
    grid-column: span 1;
  }
}
</style>
