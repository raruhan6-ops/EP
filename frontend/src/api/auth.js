import http from '../utils/http'

export const authApi = {
    async register(data) {
        return http.post('/auth/register', data)
    },

    async login(credentials) {
        return http.post('/auth/login', credentials)
    },

    async me() {
        return http.get('/auth/me')
    },

    async refresh(refreshToken) {
        return http.post('/auth/refresh', { refreshToken })
    },

    async updateProfile(data) {
        return http.put('/auth/profile', data)
    }
}
