<template>
    <div class="page-container" style="max-width:500px">
        <div class="flex-between mb-16">
            <h2>个人中心</h2>
            <el-button text @click="$router.push('/dashboard')">&lt; 返回首页</el-button>
        </div>
        <el-card>
            <el-form :model="form" label-width="80px">
                <el-form-item label="学号">{{ userInfo?.username }}</el-form-item>
                <el-form-item label="姓名">
                    <el-input v-model="form.realName" />
                </el-form-item>
                <el-form-item label="手机号">
                    <el-input v-model="form.phone" />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="handleUpdate" :loading="updating">保存修改</el-button>
                </el-form-item>
            </el-form>
        </el-card>

        <el-card style="margin-top:16px">
            <h3 style="margin-bottom:12px">修改密码</h3>
            <el-form :model="pwdForm" label-width="80px">
                <el-form-item label="原密码">
                    <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码">
                    <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="handleChangePwd" :loading="changing">修改密码</el-button>
                </el-form-item>
            </el-form>
        </el-card>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, changePassword } from '@/api/index2.js'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const userInfo = authStore.userInfo
const updating = ref(false)
const changing = ref(false)

const form = reactive({ realName: '', phone: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

onMounted(async () => {
    const res = await getProfile()
    form.realName = res.data.realName
    form.phone = res.data.phone
})

async function handleUpdate() {
    updating.value = true
    try {
        await updateProfile({ realName: form.realName, phone: form.phone })
        ElMessage.success('保存成功')
    } finally { updating.value = false }
}

async function handleChangePwd() {
    if (!pwdForm.oldPassword || !pwdForm.newPassword) {
        return ElMessage.warning('请填写完整')
    }
    changing.value = true
    try {
        await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
        ElMessage.success('密码修改成功')
        pwdForm.oldPassword = ''
        pwdForm.newPassword = ''
    } finally { changing.value = false }
}
</script>
