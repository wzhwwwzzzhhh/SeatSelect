<template>
    <el-container style="min-height:100vh">
        <el-header class="header-bar">
            <div class="header-left">
                <span class="header-logo">📚</span>
                <span class="header-title" @click="$router.push('/dashboard')">自习室预约系统</span>
            </div>
            <div class="header-right">
                <el-button text class="header-btn" :class="{ active: $route.path === '/dashboard' }" @click="$router.push('/dashboard')">首页</el-button>
                <el-button text class="header-btn" :class="{ active: $route.path === '/my-reservations' }" @click="$router.push('/my-reservations')">我的预约</el-button>
                <el-button text class="header-btn" :class="{ active: $route.path === '/scan' }" @click="$router.push('/scan')">📷 扫码</el-button>
                <el-button text class="header-btn" :class="{ active: $route.path === '/profile' }" @click="$router.push('/profile')">{{ userInfo?.realName || userInfo?.username }}</el-button>
                <el-button text class="header-btn logout-btn" @click="handleLogout">退出</el-button>
            </div>
        </el-header>
        <el-main class="main-content">
            <router-view />
        </el-main>
    </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const userInfo = authStore.userInfo

function handleLogout() {
    authStore.logout()
    router.push('/login')
}
</script>

<style scoped>
.header-bar {
    background: #fff;
    padding: 0 32px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    border-bottom: 1px solid #E2E8F0;
    height: 60px;
    position: sticky;
    top: 0;
    z-index: 100;
}
.header-left { display: flex; align-items: center; gap: 8px; }
.header-logo { font-size: 22px; }
.header-title { font-size: 17px; font-weight: 600; cursor: pointer; color: #2D3748; }
.header-title:hover { color: #6A8CAF; }
.header-right { display: flex; align-items: center; gap: 2px; }
.header-btn { font-size: 14px; color: #718096; padding: 6px 12px; border-radius: 6px; }
.header-btn:hover { background: #F7FAFC; color: #6A8CAF; }
.header-btn.active { color: #6A8CAF; font-weight: 500; background: #EBF4FF; }
.logout-btn { color: #A0AEC0 !important; }
.logout-btn:hover { color: #E53E3E !important; background: #FFF5F5 !important; }
.main-content { background: #F7F9FC; min-height: calc(100vh - 60px); }
</style>
