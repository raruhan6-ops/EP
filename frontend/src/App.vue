<template>
  <div id="app">
    <nav v-if="authStore.isAuthenticated" class="main-nav">
      <div class="nav-brand">
        <router-link to="/">😊 {{ t('common.appName') }}</router-link>
      </div>
      <div class="nav-links">
        <router-link to="/dashboard">{{ t('nav.dashboard') }}</router-link>
        <router-link to="/diary">{{ t('nav.diary') }}</router-link>
        <router-link to="/reports">{{ t('nav.reports') }}</router-link>
        <router-link to="/universe">{{ t('nav.universe') }}</router-link>
        <router-link to="/profile">{{ t('nav.profile') }}</router-link>
        <div class="lang-switcher">
          <button 
            @click="switchLocale('en')" 
            :class="{ active: locale === 'en' }"
          >EN</button>
          <button 
            @click="switchLocale('zh')" 
            :class="{ active: locale === 'zh' }"
          >中</button>
        </div>
      </div>
    </nav>
    <main>
      <router-view />
    </main>
    
    <!-- Desktop Sprite (shows when authenticated) -->
    <DesktopSprite v-if="authStore.isAuthenticated && showSprite" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from './stores/auth'
import { setLocale } from './locales'
import DesktopSprite from './components/sprite/DesktopSprite.vue'

const { t, locale } = useI18n()
const authStore = useAuthStore()
const showSprite = ref(true)

function switchLocale(lang) {
  setLocale(lang)
}

onMounted(() => {
  if (authStore.accessToken) {
    authStore.fetchUser()
  }
  
  // Register service worker
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('/sw.js')
      .then(reg => console.log('SW registered:', reg.scope))
      .catch(err => console.log('SW registration failed:', err))
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background: #1a1a2e;
  color: #fff;
  min-height: 100vh;
}

#app {
  min-height: 100vh;
}

.main-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 30px;
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  position: sticky;
  top: 0;
  z-index: 50;
}

.nav-brand a {
  color: #fff;
  text-decoration: none;
  font-size: 1.2rem;
  font-weight: 600;
}

.nav-links {
  display: flex;
  gap: 24px;
  align-items: center;
}

.nav-links a {
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  font-size: 0.95rem;
  transition: color 0.2s;
  padding: 8px 0;
  position: relative;
}

.nav-links a:hover,
.nav-links a.router-link-active {
  color: #fff;
}

.nav-links a.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #6c5ce7, #a29bfe);
  border-radius: 1px;
}

.lang-switcher {
  display: flex;
  gap: 4px;
  margin-left: 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 4px;
}

.lang-switcher button {
  padding: 6px 12px;
  border: none;
  background: transparent;
  color: rgba(255, 255, 255, 0.6);
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: all 0.2s;
}

.lang-switcher button.active {
  background: rgba(108, 92, 231, 0.5);
  color: #fff;
}

.lang-switcher button:hover:not(.active) {
  background: rgba(255, 255, 255, 0.1);
}

main {
  min-height: calc(100vh - 70px);
}

::-webkit-scrollbar {
  width: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
}

::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

::selection {
  background: rgba(108, 92, 231, 0.5);
  color: #fff;
}
</style>
