import request from '../utils/request'

export const publicApi = {
    getEmotionBuckets(bucket = 'hour', range = '24h') {
        return request({
            url: '/api/public/emotion/buckets',
            method: 'get',
            params: { bucket, range }
        })
    },

    getEmotionStream(range = '24h') {
        return request({
            url: '/api/public/emotion/stream',
            method: 'get',
            params: { range }
        })
    },

    getTreeholePosts() {
        return request({
            url: '/api/treehole',
            method: 'get'
        })
    },

    postTreehole(data) {
        return request({
            url: '/api/treehole',
            method: 'post',
            data
        })
    },

    likeTreeholePost(id) {
        return request({
            url: `/api/treehole/${id}/like`,
            method: 'post'
        })
    }
}
