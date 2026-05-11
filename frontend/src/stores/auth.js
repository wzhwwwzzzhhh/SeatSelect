import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
    const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

    const isLoggedIn = computed(() => !!userInfo.value)
    const isAdmin = computed(() => userInfo.value?.role === 1)
    const token = computed(() => userInfo.value?.token || '')

    function setUserInfo(info) {
        userInfo.value = info
        localStorage.setItem('userInfo', JSON.stringify(info))
        if (info.token) {
            localStorage.setItem('token', info.token)
        }
    }

    function logout() {
        userInfo.value = null
        localStorage.removeItem('userInfo')
        localStorage.removeItem('token')
    }

    return { userInfo, isLoggedIn, isAdmin, token, setUserInfo, logout }
})
