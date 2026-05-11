<template>
    <div class="page-container">
        <h2 style="margin-bottom:16px">仪表盘</h2>

        <el-row :gutter="16" class="mb-16">
            <el-col :span="6">
                <el-card shadow="hover">
                    <div class="text-center">
                        <div style="font-size:32px;color:#409eff;font-weight:bold">{{ stats.rooms }}</div>
                        <p style="color:#909399;margin-top:4px">自习室</p>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover">
                    <div class="text-center">
                        <div style="font-size:32px;color:#67c23a;font-weight:bold">{{ stats.seats }}</div>
                        <p style="color:#909399;margin-top:4px">总座位</p>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover">
                    <div class="text-center">
                        <div style="font-size:32px;color:#e6a23c;font-weight:bold">{{ stats.todayReservations }}</div>
                        <p style="color:#909399;margin-top:4px">今日预约</p>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover">
                    <div class="text-center">
                        <div style="font-size:32px;color:#f56c6c;font-weight:bold">{{ stats.users }}</div>
                        <p style="color:#909399;margin-top:4px">注册用户</p>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="16">
            <el-col :span="12">
                <el-card>
                    <template #header>自习室概况</template>
                    <el-table :data="roomStats" size="small" v-loading="loading">
                        <el-table-column prop="roomName" label="自习室" />
                        <el-table-column prop="totalSeats" label="总座位" width="70" />
                        <el-table-column label="今日预约" width="80">
                            <template #default="{ row }">{{ row.todayCount || 0 }}</template>
                        </el-table-column>
                        <el-table-column label="状态" width="70">
                            <template #default="{ row }">
                                <el-tag :type="row.status===1?'success':'info'" size="small">
                                    {{ row.status===1?'开放':'关闭' }}
                                </el-tag>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card>
                    <template #header>快捷操作</template>
                    <div style="display:flex;flex-wrap:wrap;gap:12px">
                        <el-button type="primary" @click="$router.push('/admin/rooms')">管理自习室</el-button>
                        <el-button type="success" @click="$router.push('/admin/seats')">管理座位</el-button>
                        <el-button type="warning" @click="$router.push('/admin/reservations')">预约记录</el-button>
                        <el-button @click="$router.push('/admin/users')">用户管理</el-button>
                        <el-button @click="$router.push('/dashboard')">返回前台</el-button>
                    </div>
                </el-card>
                <el-card style="margin-top:12px">
                    <template #header>当前系统信息</template>
                    <div style="font-size:13px;line-height:2">
                        <p>🕐 当前时间：{{ now }}</p>
                        <p>🏫 自习室数量：{{ stats.rooms }} 个</p>
                        <p>💺 座位总数：{{ stats.seats }} 个</p>
                        <p>📅 可提前预约：当天和次日</p>
                        <p>⏰ 签到时限：预约开始后15分钟内</p>
                        <p>⚠️ 违约规则：累计3次封禁7天</p>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getRooms, adminGetUsers, adminGetReservations, getRoomSeats } from '@/api/index2.js'

const loading = ref(true)
const now = ref(new Date().toLocaleString())
const stats = reactive({ rooms: 0, seats: 0, todayReservations: 0, users: 0 })
const roomStats = ref([])

onMounted(async () => {
    loading.value = true
    try {
        const today = new Date().toISOString().slice(0, 10)

        const [roomsRes, usersRes, reservationsRes] = await Promise.all([
            getRooms(), adminGetUsers(), adminGetReservations()
        ])

        const rooms = roomsRes.data
        const reservations = reservationsRes.data

        stats.rooms = rooms.length
        stats.seats = rooms.reduce((s, r) => s + r.totalSeats, 0)
        stats.users = usersRes.data.length
        stats.todayReservations = reservations.filter(r => r.reserveDate === today).length

        roomStats.value = await Promise.all(rooms.map(async r => {
            const seats = (await getRoomSeats(r.id)).data
            const todayCount = reservations.filter(res =>
                res.seatId && seats.some(s => s.id === res.seatId) &&
                res.reserveDate === today
            ).length
            return {
                id: r.id,
                roomName: r.roomName,
                totalSeats: seats.length,
                todayCount,
                status: r.status
            }
        }))
    } finally { loading.value = false }
})
</script>
