import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const http = axios.create({
    baseURL: API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Request interceptor - add JWT token
http.interceptors.request.use(
    (config) => {
        const authStore = useAuthStore()
        if (authStore.accessToken) {
            config.headers.Authorization = `Bearer ${authStore.accessToken}`
        }
        return config
    },
    (error) => Promise.reject(error)
)

// Response interceptor - handle token refresh
http.interceptors.response.use(
    (response) => response.data,
    async (error) => {
        const originalRequest = error.config
        const authStore = useAuthStore()

        // Handle 401 - try token refresh
        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true

            const refreshed = await authStore.refreshAccessToken()
            if (refreshed) {
                originalRequest.headers.Authorization = `Bearer ${authStore.accessToken}`
                return http(originalRequest)
            }

            // Refresh failed - logout
            authStore.logout()
            window.location.href = '/login'
        }

        // Return error in standard format
        return {
            success: false,
            data: null,
            error: {
                code: error.response?.data?.error?.code || 'NETWORK_ERROR',
                message: error.response?.data?.error?.message || error.message
            }
        }
    }
)

export default http
