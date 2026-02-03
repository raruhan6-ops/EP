<template>
  <div class="universe-view">
    <header class="universe-header">
      <h1>🌌 {{ t('universe.title') }}</h1>
      <p>{{ t('universe.subtitle') }}</p>
    </header>

    <div class="universe-grid">
      <!-- Particle Canvas -->
      <section class="particle-section">
        <canvas ref="canvasRef" class="particle-canvas"></canvas>
        <div class="legend">
          <span v-for="(info, key) in EMOTIONS" :key="key" class="legend-item">
            <span class="dot" :style="{ backgroundColor: info.color }"></span>
            {{ t(`emotions.${key.toLowerCase()}`) }}
          </span>
        </div>
      </section>

      <!-- Treehole Section -->
      <section class="treehole-section">
        <h2>🌳 {{ t('universe.treehole') }}</h2>
        <p class="section-desc">{{ t('universe.treeholeDesc') }}</p>

        <form @submit.prevent="postToTreehole" class="treehole-form">
          <textarea
            v-model="newPost"
            :placeholder="t('universe.postPlaceholder')"
            rows="3"
          ></textarea>
          <div class="form-row">
            <div class="emotion-select">
              <button
                v-for="(info, key) in EMOTIONS"
                :key="key"
                type="button"
                class="emotion-btn"
                :class="{ selected: selectedEmotion === key }"
                :style="{ backgroundColor: selectedEmotion === key ? info.color : 'transparent', borderColor: info.color }"
                @click="selectedEmotion = key"
              >
                {{ info.emoji }}
              </button>
            </div>
            <button type="submit" class="btn-post" :disabled="!newPost.trim()">{{ t('universe.post') }}</button>
          </div>
        </form>

        <div class="posts-list">
          <div v-for="post in treeholePosts" :key="post.id" class="post-card">
            <div class="post-emotion">
              <span class="emotion-badge" :style="{ backgroundColor: getEmotionColor(post.emotionTags) }">
                {{ getEmotionEmoji(post.emotionTags) }}
              </span>
            </div>
            <p class="post-content">{{ post.content }}</p>
            <div class="post-footer">
              <span class="post-time">{{ timeAgo(post.createdAt) }}</span>
              <button class="like-btn" @click="likePost(post.id)">
                ❤️ {{ post.likeCount }}
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { EMOTIONS } from '../stores/emotion'

const { t } = useI18n()
const canvasRef = ref(null)
const newPost = ref('')
const selectedEmotion = ref('NEUTRAL')
const treeholePosts = ref([
  { id: 1, content: 'Sometimes the quiet moments are the most healing.', emotionTags: 'CALM', likeCount: 12, createdAt: new Date(Date.now() - 3600000) },
  { id: 2, content: 'Had a breakthrough today! Finally solved that problem.', emotionTags: 'HAPPY', likeCount: 8, createdAt: new Date(Date.now() - 7200000) },
  { id: 3, content: 'Feeling a bit overwhelmed with deadlines...', emotionTags: 'ANXIOUS', likeCount: 15, createdAt: new Date(Date.now() - 10800000) }
])

let animationId = null
let particles = []

function initParticles() {
  const canvas = canvasRef.value
  if (!canvas) return
  
  const ctx = canvas.getContext('2d')
  canvas.width = canvas.offsetWidth
  canvas.height = canvas.offsetHeight

  const emotionKeys = Object.keys(EMOTIONS).filter(k => k !== 'UNKNOWN')
  
  particles = Array.from({ length: 50 }, () => {
    const emotion = emotionKeys[Math.floor(Math.random() * emotionKeys.length)]
    return {
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      radius: Math.random() * 8 + 4,
      vx: (Math.random() - 0.5) * 0.5,
      vy: (Math.random() - 0.5) * 0.5,
      color: EMOTIONS[emotion].color,
      alpha: Math.random() * 0.5 + 0.3
    }
  })

  function animate() {
    ctx.fillStyle = 'rgba(26, 26, 46, 0.1)'
    ctx.fillRect(0, 0, canvas.width, canvas.height)

    particles.forEach(p => {
      p.x += p.vx
      p.y += p.vy
      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
      ctx.fillStyle = p.color
      ctx.globalAlpha = p.alpha
      ctx.fill()
      ctx.globalAlpha = 1
    })

    animationId = requestAnimationFrame(animate)
  }

  animate()
}

function postToTreehole() {
  if (!newPost.value.trim()) return
  
  treeholePosts.value.unshift({
    id: Date.now(),
    content: newPost.value,
    emotionTags: selectedEmotion.value,
    likeCount: 0,
    createdAt: new Date()
  })
  
  newPost.value = ''
  selectedEmotion.value = 'NEUTRAL'
}

function likePost(id) {
  const post = treeholePosts.value.find(p => p.id === id)
  if (post) post.likeCount++
}

function getEmotionColor(tag) {
  const emotion = typeof tag === 'string' ? tag : 'NEUTRAL'
  return EMOTIONS[emotion]?.color || '#636E72'
}

function getEmotionEmoji(tag) {
  const emotion = typeof tag === 'string' ? tag : 'NEUTRAL'
  return EMOTIONS[emotion]?.emoji || '😐'
}

function timeAgo(date) {
  const seconds = Math.floor((new Date() - new Date(date)) / 1000)
  if (seconds < 60) return t('universe.justNow')
  if (seconds < 3600) return t('universe.minutesAgo', { n: Math.floor(seconds / 60) })
  if (seconds < 86400) return t('universe.hoursAgo', { n: Math.floor(seconds / 3600) })
  return t('universe.daysAgo', { n: Math.floor(seconds / 86400) })
}

onMounted(() => {
  initParticles()
})

onUnmounted(() => {
  if (animationId) cancelAnimationFrame(animationId)
})
</script>

<style scoped>
.universe-view {
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.universe-header {
  text-align: center;
  margin-bottom: 30px;
}

.universe-header h1 {
  color: #fff;
  font-size: 2rem;
  margin-bottom: 5px;
}

.universe-header p {
  color: rgba(255, 255, 255, 0.6);
}

.universe-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.particle-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  padding: 20px;
  position: relative;
}

.particle-canvas {
  width: 100%;
  height: 400px;
  border-radius: 12px;
  background: #1a1a2e;
}

.legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
  justify-content: center;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.85rem;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.treehole-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  padding: 24px;
}

.treehole-section h2 {
  color: #fff;
  margin-bottom: 5px;
}

.section-desc {
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 20px;
}

.treehole-form textarea {
  width: 100%;
  padding: 14px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: #fff;
  resize: none;
  margin-bottom: 12px;
}

.form-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.emotion-select {
  display: flex;
  gap: 8px;
}

.emotion-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid;
  cursor: pointer;
  transition: transform 0.2s;
}

.emotion-btn:hover {
  transform: scale(1.1);
}

.btn-post {
  padding: 10px 24px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
}

.btn-post:disabled {
  opacity: 0.5;
}

.posts-list {
  margin-top: 24px;
  display: grid;
  gap: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.post-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 16px;
}

.post-emotion {
  margin-bottom: 10px;
}

.emotion-badge {
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 0.9rem;
}

.post-content {
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.5;
  margin-bottom: 12px;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-time {
  color: rgba(255, 255, 255, 0.4);
  font-size: 0.8rem;
}

.like-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
}

.like-btn:hover {
  color: #ff6b6b;
}

@media (max-width: 900px) {
  .universe-grid {
    grid-template-columns: 1fr;
  }
}
</style>
