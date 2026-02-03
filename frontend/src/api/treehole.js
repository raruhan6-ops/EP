import http from '../utils/http'

export const treeholeApi = {
    // Get recent posts
    async getRecent(limit = 20) {
        return http.get('/treehole', { params: { limit } })
    },

    // Get hot posts
    async getHot(limit = 10) {
        return http.get('/treehole/hot', { params: { limit } })
    },

    // Post a new treehole
    async post(content, emotionLabel) {
        return http.post('/treehole', { content, emotionLabel })
    },

    // Like a post
    async like(id) {
        return http.post(`/treehole/${id}/like`)
    }
}
