<template>
    <div class="login-wrapper">
        <div class="login-bg"></div>
        <div class="login-card">
            <div class="login-header">
                <div class="login-icon">📚</div>
                <h2>自习室座位预约系统</h2>
                <p>欢迎回来，请登录您的账号</p>
            </div>
            <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
                <el-form-item prop="username">
                    <el-input v-model="form.username" placeholder="学号 / 手机号" size="large" :prefix-icon="User" />
                </el-form-item>
                <el-form-item prop="password">
                    <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password :prefix-icon="Lock" />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" size="large" class="login-btn" @click="handleLogin" :loading="loading">登 录</el-button>
                </el-form-item>
            </el-form>
            <div class="login-footer">
                <span>还没有账号？</span>
                <router-link to="/register">立即注册</router-link>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/index2.js'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
    username: [{ required: true, message: '请输入学号或手机号', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
    loading.value = true
    try {
        const res = await login(form)
        authStore.setUserInfo(res.data)
        ElMessage.success('登录成功')
        router.push(res.data.role === 1 ? '/admin/dashboard' : '/dashboard')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.login-wrapper {
    height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F7F9FC;
    position: relative;
    overflow: hidden;
}
.login-bg {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, #E8F0F8 0%, #F7F9FC 50%, #E8F0F8 100%);
    z-index: 0;
}
.login-wrapper::before {
    content: '';
    position: absolute;
    width: 600px;
    height: 600px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(106,140,175,0.06) 0%, transparent 70%);
    top: -200px;
    right: -150px;
    z-index: 0;
}
.login-wrapper::after {
    content: '';
    position: absolute;
    width: 400px;
    height: 400px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(106,140,175,0.04) 0%, transparent 70%);
    bottom: -100px;
    left: -100px;
    z-index: 0;
}
.login-card {
    position: relative;
    z-index: 1;
    width: 400px;
    padding: 40px;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 10px 40px rgba(0,0,0,0.06);
    border: 1px solid #E2E8F0;
}
.login-header { text-align: center; margin-bottom: 32px; }
.login-icon { font-size: 40px; margin-bottom: 12px; }
.login-header h2 { font-size: 22px; color: #2D3748; margin-bottom: 6px; }
.login-header p { font-size: 14px; color: #A0AEC0; }
.login-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }
.login-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(106,140,175,0.3); }
.login-footer { text-align: center; font-size: 14px; color: #A0AEC0; margin-top: 8px; }
.login-footer a { color: #6A8CAF; text-decoration: none; margin-left: 4px; font-weight: 500; }
.login-footer a:hover { text-decoration: underline; }
</style>
