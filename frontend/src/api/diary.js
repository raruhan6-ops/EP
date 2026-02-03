import http from '../utils/http'

export const diaryApi = {
    async list(params = {}) {
        return http.get('/diary', { params })
    },

    async get(id) {
        return http.get(`/diary/${id}`)
    },

    async create(data) {
        return http.post('/diary', data)
    },

    async update(id, data) {
        return http.put(`/diary/${id}`, data)
    },

    async delete(id) {
        return http.delete(`/diary/${id}`)
    },

    // AI Analysis
    async analyze(id) {
        return http.post(`/diary/${id}/analyze`)
    },

    async getAnalysis(id) {
        return http.get(`/diary/${id}/analysis`)
    },

    // Suggestions
    async getSuggestions(id) {
        return http.get(`/diary/${id}/suggestions`)
    },

    async submitFeedback(suggestionId, helpful) {
        return http.post(`/suggestions/${suggestionId}/feedback`, { helpful })
    }
}
