<template>
    <div class="register-wrapper">
        <div class="register-bg"></div>
        <div class="register-card">
            <div class="register-header">
                <div class="register-icon">📝</div>
                <h2>注册账号</h2>
                <p>创建您的自习室预约账号</p>
            </div>
            <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
                <el-form-item prop="username">
                    <el-input v-model="form.username" placeholder="学号" size="large" :prefix-icon="User" />
                </el-form-item>
                <el-form-item prop="realName">
                    <el-input v-model="form.realName" placeholder="真实姓名" size="large" />
                </el-form-item>
                <el-form-item prop="password">
                    <el-input v-model="form.password" type="password" placeholder="密码(至少6位)" size="large" show-password :prefix-icon="Lock" />
                </el-form-item>
                <el-form-item prop="phone">
                    <el-input v-model="form.phone" placeholder="手机号（可用于登录）" size="large" />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" size="large" class="register-btn" @click="handleRegister" :loading="loading">注 册</el-button>
                </el-form-item>
            </el-form>
            <div class="register-footer">
                <span>已有账号？</span>
                <router-link to="/login">去登录</router-link>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { register } from '@/api/index2.js'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '', realName: '', phone: '' })
const rules = {
    username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
    password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

async function handleRegister() {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
    loading.value = true
    try {
        await register(form)
        ElMessage.success('注册成功，请登录')
        router.push('/login')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.register-wrapper {
    height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F7F9FC;
    position: relative;
    overflow: hidden;
}
.register-bg {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, #E8F0F8 0%, #F7F9FC 50%, #E8F0F8 100%);
    z-index: 0;
}
.register-wrapper::before {
    content: '';
    position: absolute;
    width: 500px;
    height: 500px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(106,140,175,0.06) 0%, transparent 70%);
    top: -150px;
    left: -100px;
    z-index: 0;
}
.register-card {
    position: relative;
    z-index: 1;
    width: 400px;
    padding: 40px;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 10px 40px rgba(0,0,0,0.06);
    border: 1px solid #E2E8F0;
}
.register-header { text-align: center; margin-bottom: 28px; }
.register-icon { font-size: 40px; margin-bottom: 12px; }
.register-header h2 { font-size: 22px; color: #2D3748; margin-bottom: 6px; }
.register-header p { font-size: 14px; color: #A0AEC0; }
.register-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }
.register-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(106,140,175,0.3); }
.register-footer { text-align: center; font-size: 14px; color: #A0AEC0; margin-top: 8px; }
.register-footer a { color: #6A8CAF; text-decoration: none; margin-left: 4px; font-weight: 500; }
.register-footer a:hover { text-decoration: underline; }
</style>
