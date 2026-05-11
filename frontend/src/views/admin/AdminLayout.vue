<template>
    <el-container style="height:100vh">
        <el-aside width="200px" style="background:#2D3748">
            <div style="height:60px;display:flex;align-items:center;justify-content:center;color:#fff;font-size:16px;font-weight:600;border-bottom:1px solid rgba(255,255,255,0.08)">
                📚 管理后台
            </div>
            <el-menu :default-active="route.path" router background-color="#2D3748" text-color="#CBD5E0" active-text-color="#fff">
                <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon>仪表盘</el-menu-item>
                <el-menu-item index="/admin/rooms"><el-icon><OfficeBuilding /></el-icon>自习室管理</el-menu-item>
                <el-menu-item index="/admin/seats"><el-icon><Grid /></el-icon>座位管理</el-menu-item>
                <el-menu-item index="/admin/reservations"><el-icon><Document /></el-icon>预约记录</el-menu-item>
                <el-menu-item index="/admin/users"><el-icon><UserFilled /></el-icon>用户管理</el-menu-item>
            </el-menu>
        </el-aside>
        <el-container>
            <el-header style="background:#fff;border-bottom:1px solid #E2E8F0;display:flex;align-items:center;justify-content:space-between;padding:0 20px;height:50px">
                <span style="color:#A0AEC0;font-size:14px">自习室座位预约系统</span>
                <div style="display:flex;align-items:center;gap:8px">
                    <el-button text style="color:#718096;font-size:13px" @click="$router.push('/dashboard')">返回前台</el-button>
                    <el-button text style="color:#A0AEC0;font-size:13px" @click="handleLogout">退出</el-button>
                </div>
            </el-header>
            <el-main style="background:#f0f2f5;overflow-y:auto">
                <router-view />
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

function handleLogout() {
    authStore.logout()
    router.push('/login')
}
</script>
