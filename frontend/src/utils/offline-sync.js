/**
 * Offline Sync Utility
 * Handles localStorage/IndexedDB for offline capabilities
 */

const STORAGE_KEYS = {
  DRAFT: 'ep_diary_draft',
  SPRITE_POS: 'ep_sprite_pos',
  OFFLINE_LOGS: 'ep_offline_logs',
  LAST_SYNC: 'ep_last_sync'
}

import axios from 'axios'

export const offlineSync = {
  // Sprite Position
  saveSpritePosition(x, y) {
    localStorage.setItem(STORAGE_KEYS.SPRITE_POS, JSON.stringify({ x, y }))
  },

  getSpritePosition() {
    const pos = localStorage.getItem(STORAGE_KEYS.SPRITE_POS)
    return pos ? JSON.parse(pos) : null
  },

  // Diary Draft
  saveDraft(content, title, tags) {
    const draft = {
      content,
      title,
      tags,
      updatedAt: new Date().toISOString()
    }
    localStorage.setItem(STORAGE_KEYS.DRAFT, JSON.stringify(draft))
  },

  getDraft() {
    const draft = localStorage.getItem(STORAGE_KEYS.DRAFT)
    return draft ? JSON.parse(draft) : null
  },

  clearDraft() {
    localStorage.removeItem(STORAGE_KEYS.DRAFT)
  },

  // Offline Logs
  async logMood(emotion, moodLevel) {
    const isOnline = navigator.onLine

    if (isOnline) {
      try {
        await axios.post('/api/emotion-logs', { emotion, moodLevel })
        return true
      } catch (e) {
        console.warn('Online log failed, saving offline', e)
        // Fallback to offline
      }
    }

    // Save offline
    const logs = this.getOfflineLogs()
    logs.push({
      emotion,
      moodLevel,
      createdAt: new Date().toISOString(),
      id: Date.now() // temporary ID
    })
    localStorage.setItem(STORAGE_KEYS.OFFLINE_LOGS, JSON.stringify(logs))
    return false // indicates offline save
  },

  getOfflineLogs() {
    const logs = localStorage.getItem(STORAGE_KEYS.OFFLINE_LOGS)
    return logs ? JSON.parse(logs) : []
  },

  clearOfflineLogs() {
    localStorage.removeItem(STORAGE_KEYS.OFFLINE_LOGS)
  },

  // Sync Process
  async syncOfflineLogs() {
    const logs = this.getOfflineLogs()
    if (logs.length === 0) return

    try {
      // We need to map logs to the expected format if needed, 
      // but here we just pass them as is since the controller expects similar structure
      // Wait, the controller expects List<QuickLogRequest>
      
      const requests = logs.map(log => ({
        emotion: log.emotion,
        moodLevel: log.moodLevel
      }))

      await axios.post('/api/emotion-logs/batch', requests)
      
      // Clear logs on success
      this.clearOfflineLogs()
      console.log(`Synced ${logs.length} offline logs`)
    } catch (e) {
      console.error('Sync failed', e)
    }
  }
}

// Auto-sync when coming online
window.addEventListener('online', () => {
    offlineSync.syncOfflineLogs()
})
