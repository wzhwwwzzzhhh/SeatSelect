<template>
    <div class="page-container">
        <div class="flex-between mb-16">
            <h2>自习室管理</h2>
            <div style="display:flex;gap:8px">
                <el-input v-model="searchText" placeholder="搜索楼栋/名称" prefix-icon="Search" clearable size="small" style="width:180px" />
                <el-button type="primary" @click="showDialog=true">新增自习室</el-button>
            </div>
        </div>
        <el-table :data="filteredRooms" stripe v-loading="loading" empty-text="暂无自习室">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="roomName" label="名称" min-width="140" />
            <el-table-column prop="building" label="楼栋" width="80" />
            <el-table-column prop="floor" label="楼层" width="60" />
            <el-table-column prop="totalSeats" label="座位数" width="80" />
            <el-table-column label="开放时间" width="150">
                <template #default="{ row }">{{ row.openTime }} - {{ row.closeTime }}</template>
            </el-table-column>
            <el-table-column label="状态" width="80">
                <template #default="{ row }">
                    <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
                    @change="(val) => handleToggleStatus(row.id, val)" />
                </template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
                <template #default="{ row }">
                    <el-button size="small" type="primary" plain @click="viewSeats(row)">查看座位</el-button>
                    <el-button size="small" @click="editRoom(row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-dialog v-model="showDialog" :title="isEdit?'编辑自习室':'新增自习室'" width="420px">
            <el-form :model="form" label-width="80px" ref="formRef" :rules="rules">
                <el-form-item label="名称" prop="roomName">
                    <el-input v-model="form.roomName" placeholder="如：A栋一楼自习室" />
                </el-form-item>
                <el-form-item label="楼栋" prop="building">
                    <el-input v-model="form.building" placeholder="如：A栋" />
                </el-form-item>
                <el-form-item label="楼层" prop="floor">
                    <el-input-number v-model="form.floor" :min="1" :max="10" />
                </el-form-item>
                <el-form-item label="座位数" prop="totalSeats">
                    <el-input-number v-model="form.totalSeats" :min="1" :max="500" />
                </el-form-item>
                <el-form-item label="开放时间">
                    <el-time-picker v-model="form.openTime" format="HH:mm" value-format="HH:mm:ss" />
                </el-form-item>
                <el-form-item label="关闭时间">
                    <el-time-picker v-model="form.closeTime" format="HH:mm" value-format="HH:mm:ss" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showDialog=false">取消</el-button>
                <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getRooms, adminCreateRoom, adminUpdateRoom, adminDeleteRoom, adminToggleRoomStatus } from '@/api/index2.js'

const router = useRouter()
const rooms = ref([])
const loading = ref(true)
const showDialog = ref(false)
const saving = ref(false)
const isEdit = ref(false)
const searchText = ref('')
const formRef = ref(null)

const form = reactive({ id: null, roomName: '', building: '', floor: 1, totalSeats: 30, openTime: '08:00:00', closeTime: '22:00:00' })
const rules = {
    roomName: [{ required: true, message: '请输入自习室名称', trigger: 'blur' }],
    building: [{ required: true, message: '请输入楼栋', trigger: 'blur' }],
    floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
    totalSeats: [{ required: true, message: '请输入座位数', trigger: 'blur' }]
}

const filteredRooms = computed(() => {
    if (!searchText.value) return rooms.value
    const keyword = searchText.value.toLowerCase()
    return rooms.value.filter(r =>
        r.roomName.toLowerCase().includes(keyword) ||
        (r.building || '').toLowerCase().includes(keyword)
    )
})

async function loadData() {
    loading.value = true
    try { rooms.value = (await getRooms()).data } finally { loading.value = false }
}

function viewSeats(room) {
    router.push({ path: '/admin/seats', query: { roomId: room.id, roomName: room.roomName } })
}

async function handleToggleStatus(id, status) {
    try {
        await adminToggleRoomStatus(id, status)
        ElMessage.success(status === 1 ? '自习室已开放' : '自习室已关闭')
    } catch { await loadData() }
}

function editRoom(room) {
    isEdit.value = true
    Object.assign(form, room)
    showDialog.value = true
}

function resetForm() {
    isEdit.value = false
    form.id = null; form.roomName = ''; form.building = ''; form.floor = 1
    form.totalSeats = 30; form.openTime = '08:00:00'; form.closeTime = '22:00:00'
}

async function handleSave() {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
    saving.value = true
    try {
        if (isEdit.value) await adminUpdateRoom({ ...form })
        else await adminCreateRoom({ ...form })
        ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
        showDialog.value = false
        resetForm()
        await loadData()
    } finally { saving.value = false }
}

async function handleDelete(id) {
    try {
        await ElMessageBox.confirm('确定删除该自习室？所有座位将同步删除，不可恢复。')
        await adminDeleteRoom(id)
        ElMessage.success('已删除')
        await loadData()
    } catch { }
}

onMounted(loadData)
</script>
