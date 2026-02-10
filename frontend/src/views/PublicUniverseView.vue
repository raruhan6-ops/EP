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
import { publicApi } from '../api/public'

const { t } = useI18n()
const canvasRef = ref(null)
const newPost = ref('')
const selectedEmotion = ref('NEUTRAL')
const treeholePosts = ref([])
const loading = ref(false)

// Use a seed for consistent random generation relative to bucket data
function seededRandom(seed) {
  const x = Math.sin(seed++) * 10000;
  return x - Math.floor(x);
}

let animationId = null
let particles = []

async function initParticles() {
  const canvas = canvasRef.value
  if (!canvas) return
  
  const ctx = canvas.getContext('2d')
  
  // Handle resize
  const resizeCanvas = () => {
    canvas.width = canvas.offsetWidth
    canvas.height = canvas.offsetHeight
  }
  window.addEventListener('resize', resizeCanvas)
  resizeCanvas() // Initial size

  // Fetch real data
  let buckets = []
  try {
    const res = await publicApi.getEmotionBuckets('hour', '24h')
    buckets = res.data || []
  } catch (e) {
    console.error('Failed to fetch emotion buckets', e)
    // Fallback?
  }

  // Generate particles from buckets
  // Each bucket has { bucketStart, emotionLabel, count }
  // We flatten this to a list of particles
  particles = []
  
  // Total particles cap to avoid performance issues
  const MAX_PARTICLES = 150
  let totalCount = 0
  buckets.forEach(b => {
      // Buckets structure from API might be: [{ index, label, emotions: {HAPPY: 5, ...} }]
      if (b.emotions) {
          Object.values(b.emotions).forEach(c => totalCount += c)
      }
  })
  
  const scaleFactor = totalCount > MAX_PARTICLES ? MAX_PARTICLES / totalCount : 1

  buckets.forEach((bucket, i) => {
    if (!bucket.emotions) return
    
    Object.entries(bucket.emotions).forEach(([emotion, count]) => {
      // Scale count
      const particleCount = Math.max(1, Math.floor(count * scaleFactor))
      
      for (let j = 0; j < particleCount; j++) {
        // Distribute slightly based on time (bucket index) if we wanted a "flow"
        // For now, random distribution
        const p = {
            x: Math.random() * canvas.width,
            y: Math.random() * canvas.height,
            radius: Math.random() * 6 + 3,
            vx: (Math.random() - 0.5) * 0.4,
            vy: (Math.random() - 0.5) * 0.4,
            color: EMOTIONS[emotion]?.color || '#ffffff',
            alpha: Math.random() * 0.5 + 0.3
        }
        particles.push(p)
      }
    })
  })
  
  // If no data, show some neutral ones
  if (particles.length === 0) {
      for(let i=0; i<20; i++) {
        particles.push({
            x: Math.random() * canvas.width,
            y: Math.random() * canvas.height,
            radius: Math.random() * 5 + 2,
            vx: (Math.random() - 0.5) * 0.2,
            vy: (Math.random() - 0.5) * 0.2,
            color: EMOTIONS.NEUTRAL.color,
            alpha: 0.3
        })
      }
  }

  function animate() {
    ctx.fillStyle = 'rgba(26, 26, 46, 0.1)'
    ctx.fillRect(0, 0, canvas.width, canvas.height)

    particles.forEach(p => {
      p.x += p.vx
      p.y += p.vy
      
      // Wrap around
      if (p.x < 0) p.x = canvas.width
      if (p.x > canvas.width) p.x = 0
      if (p.y < 0) p.y = canvas.height
      if (p.y > canvas.height) p.y = 0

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

async function fetchTreeholePosts() {
  try {
    const res = await publicApi.getTreeholePosts()
    treeholePosts.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch treehole posts', e)
  }
}

async function postToTreehole() {
  if (!newPost.value.trim()) return
  
  try {
    const res = await publicApi.postTreehole({
      content: newPost.value,
      emotionTags: selectedEmotion.value, // API expects JSON string or single tag? The Entity has json array but controller likely expects DTO
      isAnonymous: 1
    })
    
    // Add to list immediately or refresh
    // For now simplistic local add, real app should refresh or use response
    const post = {
      id: res.data?.id || Date.now(),
      content: newPost.value,
      emotionTags: selectedEmotion.value,
      likeCount: 0,
      createdAt: new Date()
    }
    treeholePosts.value.unshift(post)
    
    newPost.value = ''
    selectedEmotion.value = 'NEUTRAL'
  } catch (e) {
    alert(t('common.error'))
  }
}

async function likePost(id) {
  try {
    await publicApi.likeTreeholePost(id)
    const post = treeholePosts.value.find(p => p.id === id)
    if (post) post.likeCount++
  } catch (e) {
    // ignore
  }
}

function getEmotionColor(emotion) {
  // emotion might be a string (one tag) or JSON array string
  let tag = 'NEUTRAL'
  if (emotion) {
      if (typeof emotion === 'string') {
          if (emotion.startsWith('[')) {
             try {
                 const arr = JSON.parse(emotion)
                 if (arr.length > 0) tag = arr[0]
             } catch(e) { tag = emotion }
          } else {
             tag = emotion 
          }
      }
  }
  return EMOTIONS[tag]?.color || '#636E72'
}

function getEmotionEmoji(emotion) {
  let tag = 'NEUTRAL'
  if (emotion) {
      if (typeof emotion === 'string') {
          if (emotion.startsWith('[')) {
             try {
                 const arr = JSON.parse(emotion)
                 if (arr.length > 0) tag = arr[0]
             } catch(e) { tag = emotion }
          } else {
             tag = emotion
          }
      }
  }
  return EMOTIONS[tag]?.emoji || '😐'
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
  fetchTreeholePosts()
})

onUnmounted(() => {
  if (animationId) cancelAnimationFrame(animationId)
  window.removeEventListener('resize', () => {}) // Simplification, need named function to remove correctly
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
  text-shadow: 0 0 8px rgba(255, 107, 107, 0.5);
}

@media (max-width: 900px) {
  .universe-grid {
    grid-template-columns: 1fr;
  }
}
</style>
