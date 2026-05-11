<template>
    <div class="page-container">
        <div class="flex-between mb-16">
            <h2>我的预约</h2>
            <el-button text @click="$router.push('/dashboard')">&lt; 返回首页</el-button>
        </div>
        <el-table :data="reservations" stripe v-loading="loading" style="width:100%">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="座位" width="120">
                <template #default="{ row }">{{ row.seatNumber || '--' }}</template>
            </el-table-column>
            <el-table-column label="自习室" min-width="140">
                <template #default="{ row }">{{ row.roomName || '--' }}</template>
            </el-table-column>
            <el-table-column prop="reserveDate" label="日期" width="120" />
            <el-table-column label="时间" width="150">
                <template #default="{ row }">{{ row.startHour }}:00 - {{ row.endHour }}:00</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
                <template #default="{ row }">
                    <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                    <el-button v-if="row.status === 1" type="success" size="small" @click="handleCheckIn(row)">签到</el-button>
                    <el-button v-if="row.status === 1" type="warning" size="small" @click="handleCancel(row)">取消</el-button>
                    <el-button v-if="[1,2].includes(row.status)" type="info" size="small" @click="showQr(row)">二维码</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-dialog v-model="qrDialog" title="预约凭证" width="380px">
            <div class="text-center">
                <img v-if="qrImage" :src="qrImage" style="width:200px;height:200px;border:1px solid #E2E8F0;border-radius:8px;padding:8px;background:#fff" />
                <p style="margin-top:10px;font-size:13px;color:#718096;line-height:1.6">
                    此二维码包含座位信息<br>
                    <span style="color:#A0AEC0;font-size:12px">（部署后可打印张贴在座位上，供扫码识别）</span>
                </p>
            </div>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyReservations, cancelReservation, checkIn, getSeatQrCode, getRoomSeats, getRooms } from '@/api/index2.js'

const loading = ref(true)
const reservations = ref([])
const qrDialog = ref(false)
const qrImage = ref('')
const allSeats = ref([])
const allRooms = ref([])

function statusText(s) {
    return ['已取消', '待使用', '使用中', '已完成', '已违约'][s] || '未知'
}
function statusType(s) {
    return ['info', 'primary', 'success', '', 'danger'][s] || 'info'
}

async function loadData() {
    loading.value = true
    try {
        const [res, roomsRes] = await Promise.all([getMyReservations(), getRooms()])
        reservations.value = res.data
        allRooms.value = roomsRes.data

        const allSeatPromises = roomsRes.data.map(r => getRoomSeats(r.id))
        const seatResults = await Promise.all(allSeatPromises)
        const seatMap = {}
        seatResults.forEach(sr => sr.data.forEach(s => { seatMap[s.id] = s }))

        reservations.value = res.data.map(r => {
            const seat = seatMap[r.seatId]
            return { ...r, seatNumber: seat?.seatNumber, roomId: seat?.roomId }
        })
        reservations.value.forEach(r => {
            const room = allRooms.value.find(rm => rm.id === r.roomId)
            r.roomName = room?.roomName
        })
    } finally {
        loading.value = false
    }
}

async function handleCheckIn(row) {
    try {
        await checkIn(row.id)
        ElMessage.success('签到成功！')
        await loadData()
    } catch { }
}

async function handleCancel(row) {
    try {
        await cancelReservation(row.id)
        ElMessage.success('已取消')
        await loadData()
    } catch { }
}

async function showQr(row) {
    try {
        const res = await getSeatQrCode(row.seatId)
        qrImage.value = res.data.qrImage
        qrDialog.value = true
    } catch { }
}

onMounted(loadData)
</script>
