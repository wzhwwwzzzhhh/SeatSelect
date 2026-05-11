<template>
    <div class="page-container">
        <div class="flex-between mb-16">
            <div style="display:flex;gap:8px;align-items:center">
                <el-button text @click="$router.push('/admin/rooms')">&lt; 返回</el-button>
                <h2 style="margin:0">座位管理</h2>
            </div>
            <div style="display:flex;gap:8px">
                <el-select v-model="roomId" placeholder="选择自习室" @change="onRoomChange" style="width:180px">
                    <el-option v-for="r in rooms" :key="r.id" :label="r.roomName" :value="r.id" />
                </el-select>
                <el-dropdown v-if="roomId" @command="handleCommand">
                    <el-button type="primary">+ 新增 <el-icon><ArrowDown /></el-icon></el-button>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item command="single">新增单个座位</el-dropdown-item>
                            <el-dropdown-item command="batch">批量生成座位</el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>

        <el-alert v-if="currentRoom" :title="currentRoom.roomName + ' - 共 ' + seats.length + ' 个座位'" type="info" :closable="false" show-icon style="margin-bottom:12px" />

        <div style="display:flex;gap:12px;margin-bottom:12px">
            <el-radio-group v-model="viewMode" size="small">
                <el-radio-button value="table">列表视图</el-radio-button>
                <el-radio-button value="grid">座位布局</el-radio-button>
            </el-radio-group>
            <el-tag v-if="viewMode==='grid'" size="small" type="warning" style="margin-left:8px">
                绿色=可用 灰色=维护 点击切换状态
            </el-tag>
        </div>

        <div v-if="!roomId" class="text-center" style="padding:60px;color:#909399">请选择一个自习室</div>

        <el-table v-else-if="viewMode==='table'" :data="seats" stripe v-loading="loading" empty-text="暂无座位">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="seatNumber" label="座位编号" />
            <el-table-column prop="zone" label="区域" />
            <el-table-column label="位置" width="120">
                <template #default="{ row }">{{ row.rowNum }}行 {{ row.colNum }}列</template>
            </el-table-column>
            <el-table-column label="插座" width="60">
                <template #default="{ row }">{{ row.hasSocket?'是':'否' }}</template>
            </el-table-column>
            <el-table-column label="靠窗" width="60">
                <template #default="{ row }">{{ row.isWindow?'是':'否' }}</template>
            </el-table-column>
            <el-table-column label="状态" width="80">
                <template #default="{ row }">
                    <el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'可用':'维护' }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="260">
                <template #default="{ row }">
                    <el-button size="small" type="primary" plain @click="viewQrCode(row)">二维码</el-button>
                    <el-button size="small" :type="row.status===1?'warning':'success'" @click="toggleStatus(row)">
                        {{ row.status===1?'维护':'启用' }}
                    </el-button>
                    <el-popconfirm title="确定删除此座位？" @confirm="handleDelete(row)">
                        <template #reference>
                            <el-button size="small" type="danger">删除</el-button>
                        </template>
                    </el-popconfirm>
                </template>
            </el-table-column>
        </el-table>

        <div v-else-if="viewMode==='grid'" v-loading="loading">
            <div v-for="(group, zone) in groupedSeats" :key="zone" class="card">
                <h4 style="margin-bottom:8px;color:#606266">{{ zone }}</h4>
                <div class="seat-grid" :style="{ gridTemplateColumns: `repeat(${maxCol}, 1fr)` }">
                    <div v-for="seat in group" :key="seat.id"
                        class="seat-item" :class="seat.status===1?'seat-available':'seat-maintenance'"
                        @click="toggleStatus(seat)">
                        <span class="seat-label">{{ seat.seatNumber.split('-').pop() }}</span>
                        <span class="seat-icon">{{ seat.hasSocket ? '🔌' : '' }}{{ seat.isWindow ? '🪟' : '' }}</span>
                    </div>
                </div>
                <div class="text-center" style="margin-top:8px;color:#909399;font-size:12px">
                    * 点击座位可切换可用/维护状态
                </div>
            </div>
        </div>

        <el-dialog v-model="showSingleDialog" title="新增座位" width="400px">
            <el-form :model="singleForm" label-width="80px">
                <el-form-item label="座位编号"><el-input v-model="singleForm.seatNumber" placeholder="如：A-01-01" /></el-form-item>
                <el-form-item label="区域"><el-input v-model="singleForm.zone" placeholder="如：A区" /></el-form-item>
                <el-form-item label="行号"><el-input-number v-model="singleForm.rowNum" :min="1" /></el-form-item>
                <el-form-item label="列号"><el-input-number v-model="singleForm.colNum" :min="1" /></el-form-item>
                <el-form-item label="插座"><el-switch v-model="singleForm.hasSocket" :active-value="1" :inactive-value="0" /></el-form-item>
                <el-form-item label="靠窗"><el-switch v-model="singleForm.isWindow" :active-value="1" :inactive-value="0" /></el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showSingleDialog=false">取消</el-button>
                <el-button type="primary" @click="handleAddSingle" :loading="savingSingle">新增</el-button>
            </template>
        </el-dialog>

        <el-dialog v-model="showBatchDialog" title="批量生成座位" width="420px">
            <el-alert title="将根据行数和列数自动生成座位编号" type="info" :closable="false" show-icon style="margin-bottom:16px" />
            <el-form :model="batchForm" label-width="100px">
                <el-form-item label="区域名称"><el-input v-model="batchForm.zone" placeholder="如：A区" /></el-form-item>
                <el-form-item label="起始行">
                    <el-input-number v-model="batchForm.startRow" :min="1" />
                </el-form-item>
                <el-form-item label="结束行">
                    <el-input-number v-model="batchForm.endRow" :min="1" />
                </el-form-item>
                <el-form-item label="起始列">
                    <el-input-number v-model="batchForm.startCol" :min="1" />
                </el-form-item>
                <el-form-item label="结束列">
                    <el-input-number v-model="batchForm.endCol" :min="1" />
                </el-form-item>
                <el-form-item label="插座">
                    <el-switch v-model="batchForm.hasSocket" :active-value="1" :inactive-value="0" />
                </el-form-item>
                <el-form-item label="靠窗">
                    <el-switch v-model="batchForm.isWindow" :active-value="1" :inactive-value="0" />
                </el-form-item>
            </el-form>
            <div v-if="batchPreview" class="card" style="margin-top:8px">
                <p style="font-weight:bold;margin-bottom:4px">预览（共 {{ batchPreview }} 个座位）：</p>
                <p style="font-size:12px;color:#909399">
                    {{ batchForm.zone }} {{ batchForm.startRow }}行~{{ batchForm.endRow }}行，
                    {{ batchForm.startCol }}列~{{ batchForm.endCol }}列
                </p>
            </div>
            <template #footer>
                <el-button @click="showBatchDialog=false">取消</el-button>
                <el-button type="primary" @click="handleBatchAdd" :loading="savingBatch">确认生成</el-button>
            </template>
        </el-dialog>

        <el-dialog v-model="showQrDialog" title="座位二维码" width="380px">
            <div class="text-center">
                <p style="margin-bottom:8px;font-weight:bold;font-size:15px;color:#2D3748">{{ qrSeat?.seatNumber }}</p>
                <img v-if="qrImage" :src="qrImage" style="width:240px;height:240px;border:1px solid #E2E8F0;border-radius:8px;padding:8px;background:#fff" />
                <p style="margin-top:10px;font-size:12px;color:#A0AEC0">可截图或下载打印后张贴在座位上</p>
                <el-button v-if="qrImage" type="primary" size="small" style="margin-top:10px" @click="downloadQrCode">
                    下载二维码
                </el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getRooms, getRoomSeats, adminCreateSeat, adminToggleSeatStatus, adminDeleteSeat, getSeatQrCode } from '@/api/index2.js'

const route = useRoute()
const rooms = ref([])
const seats = ref([])
const roomId = ref(null)
const currentRoom = ref(null)
const loading = ref(false)
const viewMode = ref('table')

const showSingleDialog = ref(false)
const savingSingle = ref(false)
const singleForm = ref({ seatNumber: '', zone: 'A区', rowNum: 1, colNum: 1, hasSocket: 1, isWindow: 0 })

const showBatchDialog = ref(false)
const savingBatch = ref(false)
const batchForm = ref({ zone: 'A区', startRow: 1, endRow: 3, startCol: 1, endCol: 5, hasSocket: 1, isWindow: 0 })

const showQrDialog = ref(false)
const qrImage = ref('')
const qrSeat = ref(null)

const batchPreview = computed(() => {
    const b = batchForm.value
    if (b.endRow < b.startRow || b.endCol < b.startCol) return 0
    return (b.endRow - b.startRow + 1) * (b.endCol - b.startCol + 1)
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

function onRoomChange() {
    currentRoom.value = rooms.value.find(r => r.id === roomId.value) || null
    loadSeats()
}

async function loadSeats() {
    if (!roomId.value) { seats.value = []; return }
    loading.value = true
    try { seats.value = (await getRoomSeats(roomId.value)).data } finally { loading.value = false }
}

function handleCommand(cmd) {
    if (cmd === 'single') showSingleDialog.value = true
    else showBatchDialog.value = true
}

async function handleAddSingle() {
    savingSingle.value = true
    try {
        await adminCreateSeat({ ...singleForm.value, roomId: roomId.value })
        ElMessage.success('新增成功')
        showSingleDialog.value = false
        await loadSeats()
    } finally { savingSingle.value = false }
}

async function handleBatchAdd() {
    const b = batchForm.value
    if (b.endRow < b.startRow || b.endCol < b.startCol) {
        return ElMessage.warning('行/列范围不正确')
    }
    savingBatch.value = true
    try {
        for (let r = b.startRow; r <= b.endRow; r++) {
            for (let c = b.startCol; c <= b.endCol; c++) {
                const seatNumber = `${b.zone}-${String(r).padStart(2, '0')}-${String(c).padStart(2, '0')}`
                try {
                    await adminCreateSeat({
                        roomId: roomId.value,
                        seatNumber,
                        zone: b.zone,
                        rowNum: r,
                        colNum: c,
                        hasSocket: b.hasSocket,
                        isWindow: b.isWindow
                    })
                } catch { }
            }
        }
        ElMessage.success(`成功生成 ${batchPreview.value} 个座位`)
        showBatchDialog.value = false
        await loadSeats()
    } finally { savingBatch.value = false }
}

async function toggleStatus(row) {
    const newStatus = row.status === 1 ? 0 : 1
    try {
        await adminToggleSeatStatus(row.id, newStatus)
        ElMessage.success(newStatus === 1 ? '已启用' : '已设为维护')
        await loadSeats()
    } catch { }
}

async function handleDelete(row) {
    try {
        await adminDeleteSeat(row.id)
        ElMessage.success(`座位 ${row.seatNumber} 已删除`)
        await loadSeats()
    } catch { }
}

async function viewQrCode(seat) {
    qrSeat.value = seat
    try {
        const res = await getSeatQrCode(seat.id)
        qrImage.value = res.data.qrImage
    } catch { qrImage.value = '' }
    showQrDialog.value = true
}

function downloadQrCode() {
    const link = document.createElement('a')
    link.href = qrImage.value
    link.download = `座位${qrSeat.value.seatNumber}.png`
    link.click()
}

watch(() => route.query, (query) => {
    if (query.roomId) {
        roomId.value = Number(query.roomId)
        onRoomChange()
    }
}, { immediate: true })

onMounted(async () => {
    rooms.value = (await getRooms()).data
    if (!roomId.value && rooms.value.length) {
        roomId.value = rooms.value[0].id
        onRoomChange()
    }
})
</script>
