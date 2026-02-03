import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
    const user = ref(null)
    const accessToken = ref(localStorage.getItem('accessToken'))
    const refreshToken = ref(localStorage.getItem('refreshToken'))

    const isAuthenticated = computed(() => !!accessToken.value)
    const currentUser = computed(() => user.value)

    async function login(credentials) {
        const response = await authApi.login(credentials)
        if (response.success) {
            setTokens(response.data.accessToken, response.data.refreshToken)
            user.value = response.data.user
        }
        return response
    }

    async function register(userData) {
        const response = await authApi.register(userData)
        if (response.success) {
            setTokens(response.data.accessToken, response.data.refreshToken)
            user.value = response.data.user
        }
        return response
    }

    async function fetchUser() {
        if (!accessToken.value) return
        try {
            const response = await authApi.me()
            if (response.success) {
                user.value = response.data
            }
        } catch (error) {
            logout()
        }
    }

    async function refreshAccessToken() {
        if (!refreshToken.value) return false
        try {
            const response = await authApi.refresh(refreshToken.value)
            if (response.success) {
                setTokens(response.data.accessToken, response.data.refreshToken)
                return true
            }
        } catch {
            logout()
        }
        return false
    }

    function setTokens(access, refresh) {
        accessToken.value = access
        refreshToken.value = refresh
        localStorage.setItem('accessToken', access)
        localStorage.setItem('refreshToken', refresh)
    }

    function logout() {
        user.value = null
        accessToken.value = null
        refreshToken.value = null
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
    }

    return {
        user,
        accessToken,
        refreshToken,
        isAuthenticated,
        currentUser,
        login,
        register,
        fetchUser,
        refreshAccessToken,
        logout
    }
})
