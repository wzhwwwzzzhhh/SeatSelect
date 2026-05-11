<template>
    <div class="page-container">
        <h2 class="mb-16">预约记录</h2>
        <el-table :data="reservations" stripe v-loading="loading" style="width:100%">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="用户" width="120">
                <template #default="{ row }">{{ row.username || '--' }}</template>
            </el-table-column>
            <el-table-column label="座位" width="120">
                <template #default="{ row }">{{ row.seatNumber || '--' }}</template>
            </el-table-column>
            <el-table-column prop="reserveDate" label="日期" width="120" />
            <el-table-column label="时间" width="140">
                <template #default="{ row }">{{ row.startHour }}:00 - {{ row.endHour }}:00</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
                <template #default="{ row }">
                    <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="签到时间" width="160">
                <template #default="{ row }">{{ row.checkInTime || '--' }}</template>
            </el-table-column>
            <el-table-column label="预约时间" width="160">
                <template #default="{ row }">{{ row.createTime }}</template>
            </el-table-column>
        </el-table>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminGetReservations, getRooms, getRoomSeats } from '@/api/index2.js'

const loading = ref(true)
const reservations = ref([])

function statusText(s) { return ['已取消', '待使用', '使用中', '已完成', '已违约'][s] || '未知' }
function statusType(s) { return ['info', 'primary', 'success', '', 'danger'][s] || 'info' }

onMounted(async () => {
    loading.value = true
    try {
        const [res, roomsRes] = await Promise.all([adminGetReservations(), getRooms()])
        const allSeats = {}
        for (const r of roomsRes.data) {
            const seats = (await getRoomSeats(r.id)).data
            seats.forEach(s => { allSeats[s.id] = s })
        }
        reservations.value = await Promise.all(res.data.map(async r => {
            const seat = allSeats[r.seatId]
            const room = roomsRes.data.find(rm => rm.id === seat?.roomId)
            return { ...r, seatNumber: seat?.seatNumber, roomName: room?.roomName }
        }))
    } finally { loading.value = false }
})
</script>
