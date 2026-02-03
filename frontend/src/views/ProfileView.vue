<template>
  <div class="profile-view">
    <header class="profile-header">
      <h1>👤 {{ t('profile.title') }}</h1>
    </header>

    <div class="profile-content" v-if="user">
      <section class="profile-card">
        <div class="avatar">
          <img v-if="user.avatarUrl" :src="user.avatarUrl" alt="Avatar" />
          <span v-else class="avatar-placeholder">{{ user.username?.charAt(0).toUpperCase() }}</span>
        </div>
        
        <div class="user-info">
          <h2>{{ user.nickname || user.username }}</h2>
          <p class="email">{{ user.email }}</p>
          <p class="bio" v-if="user.bio">{{ user.bio }}</p>
        </div>
      </section>

      <section class="settings-card">
        <h3>{{ t('profile.editProfile') }}</h3>
        <form @submit.prevent="updateProfile">
          <div class="form-group">
            <label>{{ t('profile.nickname') }}</label>
            <input v-model="form.nickname" type="text" :placeholder="t('profile.nicknamePlaceholder')" />
          </div>
          
          <div class="form-group">
            <label>{{ t('profile.bio') }}</label>
            <textarea v-model="form.bio" rows="3" :placeholder="t('profile.bioPlaceholder')"></textarea>
          </div>
          
          <button type="submit" class="btn-save" :disabled="saving">
            {{ saving ? t('common.loading') : t('profile.saveChanges') }}
          </button>
        </form>
      </section>

      <section class="settings-card">
        <h3>{{ t('profile.language') }}</h3>
        <div class="lang-options">
          <button 
            @click="switchLocale('en')" 
            :class="{ active: locale === 'en' }"
          >
            🇺🇸 English
          </button>
          <button 
            @click="switchLocale('zh')" 
            :class="{ active: locale === 'zh' }"
          >
            🇨🇳 中文
          </button>
        </div>
      </section>

      <section class="danger-zone">
        <h3>{{ t('profile.account') }}</h3>
        <button class="btn-logout" @click="handleLogout">{{ t('auth.logout') }}</button>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '../stores/auth'
import { setLocale } from '../locales'

const { t, locale } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

const saving = ref(false)
const form = reactive({
  nickname: '',
  bio: ''
})

const user = computed(() => authStore.currentUser)

onMounted(() => {
  if (user.value) {
    form.nickname = user.value.nickname || ''
    form.bio = user.value.bio || ''
  }
})

function switchLocale(lang) {
  setLocale(lang)
}

async function updateProfile() {
  saving.value = true
  try {
    console.log('Updating profile:', form)
  } finally {
    saving.value = false
  }
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.profile-view {
  padding: 30px;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  max-width: 600px;
  margin: 0 auto;
}

.profile-header h1 {
  color: #fff;
  margin-bottom: 30px;
}

.profile-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
}

.avatar img, .avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  font-size: 2rem;
  font-weight: bold;
}

.user-info h2 {
  color: #fff;
  margin-bottom: 5px;
}

.email {
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 8px;
}

.bio {
  color: rgba(255, 255, 255, 0.7);
}

.settings-card, .danger-zone {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.settings-card h3, .danger-zone h3 {
  color: #fff;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 8px;
}

.form-group input, .form-group textarea {
  width: 100%;
  padding: 12px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  color: #fff;
}

.lang-options {
  display: flex;
  gap: 12px;
}

.lang-options button {
  flex: 1;
  padding: 14px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid transparent;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
}

.lang-options button.active {
  border-color: #6c5ce7;
  background: rgba(108, 92, 231, 0.2);
  color: #fff;
}

.btn-save {
  padding: 12px 24px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
}

.btn-logout {
  padding: 12px 24px;
  background: rgba(255, 107, 107, 0.2);
  color: #ff6b6b;
  border: none;
  border-radius: 10px;
  cursor: pointer;
}
</style>
