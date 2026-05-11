<template>
    <div class="page-container">
        <div class="welcome-banner">
            <div class="banner-content">
                <h2>📚 欢迎使用自习室预约系统</h2>
                <p>选择自习室 → 查看座位 → 预约签到，轻松找到学习位置</p>
            </div>
        </div>

        <div v-if="notices.length" class="notice-card">
            <div class="notice-header">
                <span class="notice-icon">📢</span>
                <span class="notice-title">系统公告</span>
            </div>
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
                <div class="notice-item-top">
                    <span class="notice-item-title">{{ notice.title }}</span>
                    <span class="notice-date">{{ notice.publishTime?.slice(0,10) }}</span>
                </div>
                <p class="notice-content">{{ notice.content }}</p>
            </div>
        </div>

        <div class="quick-actions">
            <div class="quick-card scan-card" @click="$router.push('/scan')">
                <span class="quick-icon">📷</span>
                <div>
                    <p class="quick-title">扫码签到</p>
                    <p class="quick-desc">开启摄像头扫描座位二维码</p>
                </div>
                <span class="quick-arrow">→</span>
            </div>
            <div class="quick-card" @click="$router.push('/my-reservations')">
                <span class="quick-icon">📋</span>
                <div>
                    <p class="quick-title">我的预约</p>
                    <p class="quick-desc">查看和管理预约记录</p>
                </div>
                <span class="quick-arrow">→</span>
            </div>
        </div>

        <h3 class="section-title">🏫 选择自习室</h3>
        <el-row :gutter="20">
            <el-col v-for="room in rooms" :key="room.id" :xs="24" :sm="12" :md="8">
                <el-card shadow="never" class="room-card" @click="$router.push(`/rooms/${room.id}`)">
                    <div class="room-card-top">
                        <div>
                            <h3 class="room-name">{{ room.roomName }}</h3>
                            <p class="room-location">{{ room.building }} {{ room.floor }}楼</p>
                        </div>
                        <el-tag class="room-status" :type="room.status===1?'success':'info'" effect="plain" round>
                            {{ room.status===1 ? '开放中' : '已关闭' }}
                        </el-tag>
                    </div>
                    <div class="room-divider"></div>
                    <div class="room-stats">
                        <div class="stat-item">
                            <span class="stat-value">{{ room.totalSeats }}</span>
                            <span class="stat-label">总座位</span>
                        </div>
                        <div class="stat-item">
                            <span class="stat-value">{{ room.openTime?.slice(0,5) }}</span>
                            <span class="stat-label">开放</span>
                        </div>
                        <div class="stat-item">
                            <span class="stat-value">{{ room.closeTime?.slice(0,5) }}</span>
                            <span class="stat-label">关闭</span>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRooms, getNotices } from '@/api/index2.js'

const rooms = ref([])
const notices = ref([])

onMounted(async () => {
    const [roomsRes, noticesRes] = await Promise.all([getRooms(), getNotices()])
    rooms.value = roomsRes.data
    notices.value = noticesRes.data || []
})
</script>

<style scoped>
.welcome-banner {
    background: linear-gradient(135deg, #6A8CAF 0%, #8BAEC4 100%);
    color: #fff;
    padding: 28px 32px;
    border-radius: 12px;
    margin-bottom: 20px;
}
.welcome-banner h2 { font-size: 20px; margin-bottom: 6px; }
.welcome-banner p { font-size: 14px; opacity: 0.85; }

.notice-card {
    background: #fff;
    border-radius: 10px;
    padding: 20px 24px;
    margin-bottom: 20px;
    border: 1px solid #E2E8F0;
    border-left: 4px solid #6A8CAF;
    box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}
.notice-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.notice-icon { font-size: 18px; }
.notice-title { font-weight: 600; font-size: 15px; color: #2D3748; }
.notice-item { padding: 10px 0; border-bottom: 1px solid #F7FAFC; }
.notice-item:last-child { border-bottom: none; }
.notice-item-top { display: flex; justify-content: space-between; align-items: center; }
.notice-item-title { font-weight: 500; color: #2D3748; }
.notice-date { font-size: 12px; color: #A0AEC0; }
.notice-content { font-size: 13px; color: #718096; margin-top: 4px; line-height: 1.5; }

.section-title { font-size: 16px; color: #2D3748; margin: 0 0 12px 0; font-weight: 600; }

.quick-actions { display: flex; gap: 16px; margin-bottom: 20px; }
.quick-card {
    flex: 1;
    background: #fff;
    border: 1px solid #E2E8F0;
    border-radius: 10px;
    padding: 16px 20px;
    display: flex;
    align-items: center;
    gap: 14px;
    cursor: pointer;
    transition: all 0.2s;
}
.quick-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.scan-card { border-left: 4px solid #52B788; }
.quick-icon { font-size: 28px; }
.quick-title { font-weight: 600; font-size: 14px; color: #2D3748; }
.quick-desc { font-size: 12px; color: #A0AEC0; margin-top: 2px; }
.quick-arrow { margin-left: auto; color: #CBD5E0; font-size: 18px; }

.room-card { cursor: pointer; margin-bottom: 20px; transition: all 0.25s ease; border-radius: 10px; border: 1px solid #E2E8F0; }
.room-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.06); }
.room-card-top { display: flex; justify-content: space-between; align-items: flex-start; }
.room-name { font-size: 16px; color: #2D3748; margin-bottom: 2px; }
.room-location { font-size: 13px; color: #A0AEC0; }
.room-status { flex-shrink: 0; }
.room-divider { height: 1px; background: #F7FAFC; margin: 14px 0; }
.room-stats { display: flex; }
.stat-item { text-align: center; flex: 1; border-right: 1px solid #F7FAFC; }
.stat-item:last-child { border-right: none; }
.stat-value { display: block; font-size: 18px; font-weight: 700; color: #2D3748; }
.stat-label { font-size: 12px; color: #A0AEC0; margin-top: 2px; }
</style>
