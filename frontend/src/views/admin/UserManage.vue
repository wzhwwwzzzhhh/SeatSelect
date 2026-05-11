<template>
    <div class="page-container">
        <div class="flex-between mb-16">
            <h2>用户管理</h2>
            <el-button type="primary" @click="showCreateAdmin = true">创建管理员</el-button>
        </div>
        <el-table :data="users" stripe v-loading="loading">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="学号" />
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column label="角色" width="80">
                <template #default="{ row }">
                    <el-tag :type="row.role===1?'danger':'info'" size="small">{{ row.role===1?'管理员':'学生' }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
                <template #default="{ row }">
                    <el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'正常':'禁用' }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="违约" width="120">
                <template #default="{ row }">
                    <div>
                        <el-tag v-if="row.violationCount > 0" type="danger" size="small">{{ row.violationCount }}次</el-tag>
                        <el-tag v-else type="success" size="small">0次</el-tag>
                        <span v-if="row.banUntil" style="font-size:11px;color:#f56c6c;margin-left:4px">封禁中</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column label="封禁截止" width="150">
                <template #default="{ row }">{{ row.banUntil ? row.banUntil.slice(0,16) : '--' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220">
                <template #default="{ row }">
                    <el-button v-if="row.role===0" size="small" :type="row.status===1?'warning':'success'"
                        @click="toggleStatus(row)">
                        {{ row.status===1?'禁用':'启用' }}
                    </el-button>
                    <el-button v-if="row.role===0 && (row.violationCount > 0 || row.banUntil)" size="small" type="danger" plain
                        @click="handleResetViolation(row)">
                        重置违约
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-dialog v-model="showCreateAdmin" title="创建管理员" width="400px">
            <el-form :model="adminForm" label-width="70px">
                <el-form-item label="用户名">
                    <el-input v-model="adminForm.username" placeholder="管理员登录账号" />
                </el-form-item>
                <el-form-item label="姓名">
                    <el-input v-model="adminForm.realName" placeholder="真实姓名" />
                </el-form-item>
                <el-form-item label="密码">
                    <el-input v-model="adminForm.password" type="password" placeholder="密码(至少6位)" show-password />
                </el-form-item>
                <el-form-item label="手机号">
                    <el-input v-model="adminForm.phone" placeholder="手机号（可选）" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showCreateAdmin=false">取消</el-button>
                <el-button type="primary" @click="handleCreateAdmin" :loading="creating">创建</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetUsers, adminToggleUserStatus, adminResetViolation, adminCreateAdmin } from '@/api/index2.js'

const loading = ref(true)
const users = ref([])
const showCreateAdmin = ref(false)
const creating = ref(false)
const adminForm = ref({ username: '', realName: '', password: '', phone: '' })

async function loadData() {
    loading.value = true
    try {
        const res = await adminGetUsers()
        users.value = res.data
    } finally { loading.value = false }
}

async function toggleStatus(row) {
    const newStatus = row.status === 1 ? 0 : 1
    try {
        await adminToggleUserStatus(row.id, newStatus)
        ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
        await loadData()
    } catch { }
}

async function handleResetViolation(row) {
    try {
        await adminResetViolation(row.id)
        ElMessage.success(`已重置 ${row.realName || row.username} 的违约记录`)
        await loadData()
    } catch { }
}

async function handleCreateAdmin() {
    if (!adminForm.value.username || !adminForm.value.password || !adminForm.value.realName) {
        return ElMessage.warning('请填写完整信息')
    }
    if (adminForm.value.password.length < 6) {
        return ElMessage.warning('密码至少6位')
    }
    creating.value = true
    try {
        await adminCreateAdmin({ ...adminForm.value })
        ElMessage.success('管理员创建成功')
        showCreateAdmin.value = false
        adminForm.value = { username: '', realName: '', password: '', phone: '' }
        await loadData()
    } finally { creating.value = false }
}

onMounted(loadData)
</script>
