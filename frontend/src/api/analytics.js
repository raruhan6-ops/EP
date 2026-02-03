import http from '../utils/http'

export const analyticsApi = {
    // Personal analytics
    async getTrend(range = '7d') {
        return http.get('/analytics/emotion/trend', { params: { range } })
    },

    async getDistribution(range = '30d') {
        return http.get('/analytics/emotion/distribution', { params: { range } })
    },

    async getSummary(period = 'week', date = null) {
        return http.get('/analytics/emotion/summary', { params: { period, date } })
    },

    // Reports
    async generateDailyReport(date) {
        return http.post('/reports/daily', null, { params: { date } })
    },

    async generateWeeklyReport(endDate) {
        return http.post('/reports/weekly', null, { params: { endDate } })
    },

    async generateKeywordReport(keyword) {
        return http.post('/reports/keyword', null, { params: { keyword } })
    },

    async getReports(type, from, to) {
        return http.get('/reports', { params: { type, from, to } })
    },

    // Public endpoints (no auth)
    async getPublicStream(range = '24h') {
        return http.get('/public/emotion/stream', { params: { range } })
    },

    async getPublicBuckets(bucket = 'hour', range = '7d') {
        return http.get('/public/emotion/buckets', { params: { bucket, range } })
    }
}
