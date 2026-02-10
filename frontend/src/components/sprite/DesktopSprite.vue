<template>
  <div 
    class="sprite-container"
    :style="{ left: position.x + 'px', top: position.y + 'px' }"
    @mousedown="startDrag"
  >
    <canvas ref="canvasRef" width="120" height="120"></canvas>
    
    <!-- Mood popup -->
    <div v-if="showMoodPicker" class="mood-picker">
      <button
        v-for="(info, key) in EMOTIONS"
        :key="key"
        class="mood-btn"
        :style="{ backgroundColor: info.color }"
        @click="selectMood(key)"
        :title="key"
      >
        {{ info.emoji }}
      </button>
    </div>
    
    <!-- Thought bubble -->
    <div v-if="showBubble" class="thought-bubble">
      {{ bubbleText }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useEmotionStore, EMOTIONS } from '../../stores/emotion'
import { offlineSync } from '../../utils/offline-sync'

const emotionStore = useEmotionStore()

const canvasRef = ref(null)
// Initialize position from offline storage or default
const savedPos = offlineSync.getSpritePosition()
const position = ref(savedPos || { x: window.innerWidth - 150, y: window.innerHeight - 200 })

const showMoodPicker = ref(false)
const showBubble = ref(false)
const bubbleText = ref('')

let isDragging = false
let dragOffset = { x: 0, y: 0 }
let ctx = null
let animationFrame = null
let blinkTimer = null
let isBlinking = false

// Sprite state
const spriteState = ref({
  emotion: 'NEUTRAL',
  eyeOpenness: 1,
  mouthCurve: 0,
  bounce: 0
})

// Get emotion visuals
function getEmotionVisuals(emotion) {
  const visuals = {
    HAPPY: { eyeShape: 'happy', mouthCurve: 0.8, bodyColor: '#FFD93D', particleColor: '#FFE66D' },
    SAD: { eyeShape: 'sad', mouthCurve: -0.5, bodyColor: '#74B9FF', particleColor: '#81ECEC' },
    ANGRY: { eyeShape: 'angry', mouthCurve: -0.3, bodyColor: '#FF6B6B', particleColor: '#FC8181' },
    ANXIOUS: { eyeShape: 'worried', mouthCurve: -0.2, bodyColor: '#A29BFE', particleColor: '#D6BCFA' },
    CALM: { eyeShape: 'relaxed', mouthCurve: 0.3, bodyColor: '#55EFC4', particleColor: '#9AE6B4' },
    NEUTRAL: { eyeShape: 'normal', mouthCurve: 0, bodyColor: '#B2BEC3', particleColor: '#CBD5E0' }
  }
  return visuals[emotion] || visuals.NEUTRAL
}

// Draw the sprite
function draw() {
  if (!ctx) return
  
  const canvas = canvasRef.value
  const cx = canvas.width / 2
  const cy = canvas.height / 2 + spriteState.value.bounce
  const radius = 45
  
  const visuals = getEmotionVisuals(spriteState.value.emotion)
  
  // Clear
  ctx.clearRect(0, 0, canvas.width, canvas.height)
  
  // Glow effect
  const gradient = ctx.createRadialGradient(cx, cy, radius * 0.5, cx, cy, radius * 1.5)
  gradient.addColorStop(0, visuals.particleColor + '40')
  gradient.addColorStop(1, 'transparent')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, canvas.width, canvas.height)
  
  // Body
  ctx.beginPath()
  ctx.arc(cx, cy, radius, 0, Math.PI * 2)
  ctx.fillStyle = visuals.bodyColor
  ctx.fill()
  
  // Outline
  ctx.strokeStyle = 'rgba(255,255,255,0.3)'
  ctx.lineWidth = 2
  ctx.stroke()
  
  // Eyes
  const eyeY = cy - 8
  const eyeSpacing = 18
  const eyeRadius = 8
  const pupilRadius = 4
  
  // Left eye
  drawEye(cx - eyeSpacing, eyeY, eyeRadius, pupilRadius, visuals.eyeShape)
  
  // Right eye
  drawEye(cx + eyeSpacing, eyeY, eyeRadius, pupilRadius, visuals.eyeShape)
  
  // Mouth
  drawMouth(cx, cy + 15, visuals.mouthCurve)
  
  // Blush for happy
  if (spriteState.value.emotion === 'HAPPY') {
    ctx.fillStyle = 'rgba(255, 150, 150, 0.4)'
    ctx.beginPath()
    ctx.ellipse(cx - 25, cy + 5, 8, 5, 0, 0, Math.PI * 2)
    ctx.fill()
    ctx.beginPath()
    ctx.ellipse(cx + 25, cy + 5, 8, 5, 0, 0, Math.PI * 2)
    ctx.fill()
  }
}

function drawEye(x, y, radius, pupilRadius, shape) {
  const openness = spriteState.value.eyeOpenness
  
  // Eye white
  ctx.fillStyle = '#fff'
  ctx.beginPath()
  
  if (shape === 'happy') {
    // Curved happy eyes
    ctx.arc(x, y, radius, 0, Math.PI, true)
    ctx.fill()
  } else if (shape === 'sad') {
    ctx.save()
    ctx.scale(1, 0.7)
    ctx.arc(x, y / 0.7, radius, 0, Math.PI * 2)
    ctx.restore()
    ctx.fill()
  } else {
    ctx.ellipse(x, y, radius, radius * openness, 0, 0, Math.PI * 2)
    ctx.fill()
  }
  
  // Pupil (not for happy closed eyes)
  if (shape !== 'happy' && openness > 0.3) {
    ctx.fillStyle = '#2d3436'
    ctx.beginPath()
    ctx.arc(x, y, pupilRadius * openness, 0, Math.PI * 2)
    ctx.fill()
    
    // Highlight
    ctx.fillStyle = '#fff'
    ctx.beginPath()
    ctx.arc(x - 1, y - 1, 2, 0, Math.PI * 2)
    ctx.fill()
  }
  
  // Angry eyebrows
  if (shape === 'angry') {
    ctx.strokeStyle = '#2d3436'
    ctx.lineWidth = 3
    ctx.beginPath()
    const browY = y - radius - 3
    if (x < 60) {
      ctx.moveTo(x - 8, browY + 5)
      ctx.lineTo(x + 8, browY - 2)
    } else {
      ctx.moveTo(x - 8, browY - 2)
      ctx.lineTo(x + 8, browY + 5)
    }
    ctx.stroke()
  }
  
  // Worried eyebrows
  if (shape === 'worried') {
    ctx.strokeStyle = '#2d3436'
    ctx.lineWidth = 2
    ctx.beginPath()
    const browY = y - radius - 3
    if (x < 60) {
      ctx.moveTo(x - 8, browY - 2)
      ctx.lineTo(x + 8, browY + 3)
    } else {
      ctx.moveTo(x - 8, browY + 3)
      ctx.lineTo(x + 8, browY - 2)
    }
    ctx.stroke()
  }
}

function drawMouth(x, y, curve) {
  ctx.strokeStyle = '#2d3436'
  ctx.lineWidth = 3
  ctx.lineCap = 'round'
  ctx.beginPath()
  
  const width = 20
  const height = 15 * Math.abs(curve)
  
  if (curve > 0) {
    // Smile
    ctx.arc(x, y - height, width, 0.2 * Math.PI, 0.8 * Math.PI)
  } else if (curve < 0) {
    // Frown
    ctx.arc(x, y + height, width, 1.2 * Math.PI, 1.8 * Math.PI)
  } else {
    // Neutral line
    ctx.moveTo(x - 12, y)
    ctx.lineTo(x + 12, y)
  }
  ctx.stroke()
}

// Animation loop
function animate() {
  // Gentle bounce
  spriteState.value.bounce = Math.sin(Date.now() / 500) * 3
  
  draw()
  animationFrame = requestAnimationFrame(animate)
}

// Blink randomly
function startBlinking() {
  const blink = () => {
    if (!isBlinking) {
      isBlinking = true
      spriteState.value.eyeOpenness = 0.1
      setTimeout(() => {
        spriteState.value.eyeOpenness = 1
        isBlinking = false
      }, 150)
    }
    blinkTimer = setTimeout(blink, 2000 + Math.random() * 3000)
  }
  blink()
}

// Drag handling
function startDrag(e) {
  if (e.target.closest('.mood-picker') || e.target.closest('.mood-btn')) return
  
  isDragging = true
  dragOffset.x = e.clientX - position.value.x
  dragOffset.y = e.clientY - position.value.y
  
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag)
}

function onDrag(e) {
  if (!isDragging) return
  const newX = e.clientX - dragOffset.x
  const newY = e.clientY - dragOffset.y
  position.value.x = newX
  position.value.y = newY
}

function stopDrag() {
  isDragging = false
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
  
  // Save position
  offlineSync.saveSpritePosition(position.value.x, position.value.y)
  
  // Show mood picker on click release
  if (!showMoodPicker.value) {
    showMoodPicker.value = true
    setTimeout(() => { showMoodPicker.value = false }, 5000)
  }
}

// Select mood
async function selectMood(emotion) {
  showMoodPicker.value = false
  spriteState.value.emotion = emotion
  
  // Use offline sync logic
  const isOnline = await offlineSync.logMood(emotion, 1) // default level 1
  
  // Update store state regardless
  emotionStore.setMood(emotion, 1)

  // Show thought bubble
  const messages = {
    HAPPY: 'Feeling great! 🎉',
    SAD: 'It\'s okay to feel this way...',
    ANGRY: 'Taking deep breaths...',
    ANXIOUS: 'One step at a time...',
    CALM: 'Peace and balance ✨',
    NEUTRAL: 'Just being me.'
  }
  
  const offlineUnsyncMsg = !isOnline ? ' (Saved offline)' : ''
  bubbleText.value = (messages[emotion] || '') + offlineUnsyncMsg
  
  showBubble.value = true
  setTimeout(() => { showBubble.value = false }, 3000)
}

// Watch for external mood changes
watch(() => emotionStore.currentMood, (newMood) => {
  if (newMood) {
    spriteState.value.emotion = newMood
  }
})

// Auto-sync listener (also in offline-sync.js, but good to have explicit handling if needed)
window.addEventListener('online', () => {
    // Maybe show a toast
})

onMounted(() => {
  ctx = canvasRef.value?.getContext('2d')
  animate()
  startBlinking()
})

onUnmounted(() => {
  if (animationFrame) cancelAnimationFrame(animationFrame)
  if (blinkTimer) clearTimeout(blinkTimer)
})
</script>

<style scoped>
.sprite-container {
  position: fixed;
  width: 120px;
  height: 120px;
  cursor: grab;
  z-index: 9999;
  user-select: none;
}

.sprite-container:active {
  cursor: grabbing;
}

canvas {
  display: block;
  filter: drop-shadow(0 4px 20px rgba(0, 0, 0, 0.3));
}

.mood-picker {
  position: absolute;
  bottom: 130px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  padding: 12px;
  background: rgba(26, 26, 46, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.mood-btn {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 12px;
  font-size: 1.4rem;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.mood-btn:hover {
  transform: scale(1.15);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

.thought-bubble {
  position: absolute;
  bottom: 130px;
  left: 50%;
  transform: translateX(-50%);
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.95);
  color: #2d3436;
  border-radius: 16px;
  font-size: 0.9rem;
  white-space: nowrap;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  animation: fadeIn 0.3s ease;
}

.thought-bubble::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 0;
  border-left: 8px solid transparent;
  border-right: 8px solid transparent;
  border-top: 8px solid rgba(255, 255, 255, 0.95);
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>
