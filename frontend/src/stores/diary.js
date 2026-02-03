import { defineStore } from 'pinia'
import { ref } from 'vue'
import { diaryApi } from '../api/diary'

export const useDiaryStore = defineStore('diary', () => {
    const diaries = ref([])
    const currentDiary = ref(null)
    const loading = ref(false)
    const error = ref(null)

    async function fetchDiaries(params = {}) {
        loading.value = true
        error.value = null
        try {
            const response = await diaryApi.list(params)
            if (response.success) {
                diaries.value = response.data
            } else {
                error.value = response.error
            }
        } catch (e) {
            error.value = { message: e.message }
        } finally {
            loading.value = false
        }
    }

    async function fetchDiary(id) {
        loading.value = true
        error.value = null
        try {
            const response = await diaryApi.get(id)
            if (response.success) {
                currentDiary.value = response.data
            } else {
                error.value = response.error
            }
        } catch (e) {
            error.value = { message: e.message }
        } finally {
            loading.value = false
        }
    }

    async function createDiary(data) {
        loading.value = true
        try {
            const response = await diaryApi.create(data)
            if (response.success) {
                diaries.value.unshift(response.data)
                return response
            }
            return response
        } finally {
            loading.value = false
        }
    }

    async function updateDiary(id, data) {
        loading.value = true
        try {
            const response = await diaryApi.update(id, data)
            if (response.success) {
                const index = diaries.value.findIndex(d => d.id === id)
                if (index !== -1) {
                    diaries.value[index] = response.data
                }
                if (currentDiary.value?.id === id) {
                    currentDiary.value = response.data
                }
            }
            return response
        } finally {
            loading.value = false
        }
    }

    async function deleteDiary(id) {
        const response = await diaryApi.delete(id)
        if (response.success) {
            diaries.value = diaries.value.filter(d => d.id !== id)
            if (currentDiary.value?.id === id) {
                currentDiary.value = null
            }
        }
        return response
    }

    return {
        diaries,
        currentDiary,
        loading,
        error,
        fetchDiaries,
        fetchDiary,
        createDiary,
        updateDiary,
        deleteDiary
    }
})
