<template>
    <div class="page-container">
        <el-button text @click="$router.push('/dashboard')">&lt; 返回</el-button>
        <h2 style="margin:8px 0 16px">{{ room?.roomName }}</h2>

        <div class="card">
            <div class="flex-between mb-16">
                <div style="display:flex;gap:16px;align-items:center">
                    <el-date-picker v-model="reserveDate" type="date" :disabled-date="disabledDate" @change="onDateChange" value-format="YYYY-MM-DD" size="small" />
                    <el-select v-model="startHour" placeholder="开始" size="small" style="width:100px">
                        <el-option v-for="h in availableHours" :key="h" :label="h+':00'" :value="h" />
                    </el-select>
                    <span>至</span>
                    <el-select v-model="endHour" placeholder="结束" size="small" style="width:100px">
                        <el-option v-for="h in availableHours" :key="h" :label="h+':00'" :value="h" :disabled="h <= startHour" />
                    </el-select>
                    <el-button type="primary" size="small" @click="loadSeats">查询可用座位</el-button>
                </div>
                <div style="display:flex;gap:12px;font-size:12px">
                    <span><span style="display:inline-block;width:14px;height:14px;background:#E8F5E9;border:1px solid #52B788;border-radius:3px;vertical-align:middle;margin-right:4px"></span>可用</span>
                    <span><span style="display:inline-block;width:14px;height:14px;background:#FFF5F5;border:1px solid #FC8181;border-radius:3px;vertical-align:middle;margin-right:4px"></span>已预约</span>
                    <span><span style="display:inline-block;width:14px;height:14px;background:#EBF4FF;border:1px solid #6A8CAF;border-radius:3px;vertical-align:middle;margin-right:4px"></span>我的</span>
                    <span><span style="display:inline-block;width:14px;height:14px;background:#F7FAFC;border:1px solid #CBD5E0;border-radius:3px;vertical-align:middle;margin-right:4px"></span>维护</span>
                </div>
            </div>

            <div v-if="!seats.length" class="text-center" style="padding:40px;color:#909399">请选择日期和时间段查询可用座位</div>
            <div v-else>
                <div v-for="(group, zone) in groupedSeats" :key="zone" style="margin-bottom:16px">
                    <div style="font-weight:bold;margin-bottom:8px;color:#606266">{{ zone }}</div>
                    <div class="seat-grid" :style="{ gridTemplateColumns: `repeat(${maxCol}, 1fr)` }">
                        <div v-for="seat in group" :key="seat.id" class="seat-item"
                        :class="getSeatClass(seat)"
                        @click="handleSeatClick(seat)">
                        <span class="seat-label">{{ seat.seatNumber.split('-').pop() }}</span>
                        <span class="seat-icon">{{ seat.hasSocket ? '🔌' : '' }}{{ seat.isWindow ? '🪟' : '' }}</span>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <el-dialog v-model="showDialog" title="确认预约" width="380px">
        <div v-if="selectedSeat" style="padding:4px 0">
            <div style="display:flex;gap:16px;align-items:center;margin-bottom:16px;padding:12px;background:#F7FAFC;border-radius:8px">
                <div style="width:48px;height:48px;background:#EBF4FF;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:20px">💺</div>
                <div>
                    <p style="font-weight:600;font-size:15px;color:#2D3748">{{ selectedSeat.seatNumber }}</p>
                    <p style="font-size:12px;color:#A0AEC0">{{ room?.roomName }}</p>
                </div>
            </div>
            <div style="display:flex;gap:16px;margin-bottom:12px">
                <div style="flex:1;text-align:center;padding:8px;background:#F7FAFC;border-radius:6px">
                    <p style="font-size:11px;color:#A0AEC0">日期</p>
                    <p style="font-weight:600;font-size:14px;color:#2D3748">{{ reserveDate }}</p>
                </div>
                <div style="flex:1;text-align:center;padding:8px;background:#F7FAFC;border-radius:6px">
                    <p style="font-size:11px;color:#A0AEC0">时间</p>
                    <p style="font-weight:600;font-size:14px;color:#2D3748">{{ startHour }}:00 - {{ endHour }}:00</p>
                </div>
            </div>
            <p style="font-size:12px;color:#ED8936;background:#FFFAF0;padding:8px 12px;border-radius:6px">⏰ 请在 {{ startHour }}:00 前签到，超时将记为违约</p>
        </div>
        <template #footer>
            <el-button @click="showDialog=false">取消</el-button>
            <el-button type="primary" @click="handleReserve" :loading="reserving">确认预约</el-button>
        </template>
    </el-dialog>
</div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRooms, getRoomSeats, getAvailableSeats, createReservation, getMyReservations } from '@/api/index2.js'

const route = useRoute()
const room = ref(null)
const seats = ref([])
const myReservations = ref([])
const reserveDate = ref(new Date().toISOString().slice(0, 10))
const startHour = ref(8)
const endHour = ref(10)
const showDialog = ref(false)
const selectedSeat = ref(null)
const reserving = ref(false)

const allHours = Array.from({ length: 14 }, (_, i) => i + 8)

const isToday = computed(() => reserveDate.value === new Date().toISOString().slice(0, 10))

const availableHours = computed(() => {
    if (!room.value) return allHours
    const open = parseInt(room.value.openTime)
    const close = parseInt(room.value.closeTime)
    let hours = allHours.filter(h => h >= open && h <= close)
    if (isToday.value) {
        const now = new Date()
        const currentMinutes = now.getHours() * 60 + now.getMinutes()
        hours = hours.filter(h => h * 60 > currentMinutes + 30)
    }
    return hours
})

const maxCol = computed(() => {
    if (!seats.value.length) return 5
    return Math.max(...seats.value.map(s => s.colNum || 0))
})

const groupedSeats = computed(() => {
    const groups = {}
    seats.value.forEach(s => {
        const zone = s.zone || '默认区域'
        if (!groups[zone]) groups[zone] = []
        groups[zone].push(s)
    })
    return groups
})

function getSeatClass(seat) {
    if (seat.status === 0) return 'seat-item seat-maintenance'
    const mine = myReservations.value.some(r =>
        r.seatId === seat.id && r.reserveDate === reserveDate.value &&
        r.startHour < endHour.value && r.endHour > startHour.value &&
        [1, 2].includes(r.status)
    )
    if (mine) return 'seat-item seat-mine'
    if (!seat.available) return 'seat-item seat-occupied'
    if (selectedSeat.value?.id === seat.id) return 'seat-item seat-selected'
    return 'seat-item seat-available'
}

function disabledDate(time) {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    const max = new Date()
    max.setDate(max.getDate() + 1)
    max.setHours(23, 59, 59, 999)
    return time.getTime() < today.getTime() || time.getTime() > max.getTime()
}

function onDateChange() {
    if (!room.value) return
    const firstAvailable = availableHours.value[0]
    if (firstAvailable !== undefined) {
        startHour.value = firstAvailable
        endHour.value = Math.min(firstAvailable + 2, parseInt(room.value.closeTime))
    }
}

async function loadSeats() {
    if (!availableHours.value.length) {
        seats.value = []
        return
    }
    const allSeats = (await getRoomSeats(route.params.id)).data
    const myRes = (await getMyReservations()).data
    myReservations.value = myRes

    try {
        const availableData = (await getAvailableSeats(route.params.id, reserveDate.value, startHour.value, endHour.value)).data
        const availableIds = new Set(availableData.map(s => s.id))
        seats.value = allSeats.map(s => ({ ...s, available: availableIds.has(s.id) }))
    } catch {
        seats.value = allSeats.map(s => ({ ...s, available: true }))
    }
}

function handleSeatClick(seat) {
    if (seat.status === 0) return
    const mine = myReservations.value.some(r =>
        r.seatId === seat.id && r.reserveDate === reserveDate.value &&
        r.startHour < endHour.value && r.endHour > startHour.value &&
        [1, 2].includes(r.status)
    )
    if (mine) return ElMessage.info('这是你已预约的座位')
    if (!seat.available) return ElMessage.warning('该座位已被预约，请选择其他座位')
    selectedSeat.value = seat
    showDialog.value = true
}

async function handleReserve() {
    reserving.value = true
    try {
        await createReservation({
            seatId: selectedSeat.value.id,
            reserveDate: reserveDate.value,
            startHour: startHour.value,
            endHour: endHour.value
        })
        ElMessage.success('预约成功！请在 ' + startHour.value + ':00 前签到')
        showDialog.value = false
        await loadSeats()
    } finally {
        reserving.value = false
    }
}

onMounted(async () => {
    const rooms = (await getRooms()).data
    room.value = rooms.find(r => r.id === Number(route.params.id))
    if (room.value) {
        onDateChange()
        await loadSeats()
    }
})

watch(availableHours, (hours) => {
    if (!hours.length) {
        seats.value = []
        return
    }
    if (!hours.includes(startHour.value)) {
        startHour.value = hours[0]
        endHour.value = Math.min(hours[0] + 2, parseInt(room.value?.closeTime || 22))
    }
})
</script>
