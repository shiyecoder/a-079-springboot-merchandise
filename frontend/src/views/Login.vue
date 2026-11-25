<template>
  <div class="login-container">
    <div class="login-left">
      <img src="/login-bg.png" alt="周边交易" class="login-cover" />
      <div class="login-left-overlay">
        <h1>发现你喜爱的周边</h1>
        <p>手办 · 徽章 · 挂件 · 盲盒 · 周边好物，尽在这里</p>
      </div>
    </div>
    <div class="login-right">
      <div class="login-card">
        <div class="login-brand">
          <span class="brand-icon">🛍</span>
          <span class="brand-text">周边交易</span>
        </div>
        <h2 class="login-title">欢迎回来</h2>
        <p class="login-subtitle">登录你的账号，继续探索</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码"
                      prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(form)
    const { token, user } = res.data
    const userType = user.userType
    localStorage.setItem('token', token)
    localStorage.setItem('userType', userType)
    ElMessage.success('登录成功')
    if (userType === 1) {
      router.push('/admin/dashboard')
    } else if (userType === 3) {
      router.push('/merchant/dashboard')
    } else {
      router.push('/user/home')
    }
  } catch (e) {
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  background: #f0fdfa;
}

.login-left {
  flex: 1;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: stretch;
}

.login-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.login-left-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 48px 40px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.55) 0%, transparent 100%);
  color: #fff;
}

.login-left-overlay h1 {
  font-size: 30px;
  font-weight: 700;
  margin: 0 0 10px 0;
  letter-spacing: 1px;
}

.login-left-overlay p {
  font-size: 15px;
  opacity: 0.9;
  margin: 0;
  font-weight: 300;
}

.login-right {
  width: 480px;
  min-width: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  box-shadow: -4px 0 24px rgba(0, 0, 0, 0.04);
}

.login-card {
  width: 100%;
  max-width: 360px;
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 36px;
}

.brand-icon {
  font-size: 28px;
}

.brand-text {
  font-size: 20px;
  font-weight: 700;
  color: #0891b2;
}

.login-title {
  font-size: 26px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 8px 0;
}

.login-subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 32px 0;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, #06b6d4, #0891b2);
  border: none;
  letter-spacing: 4px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: linear-gradient(135deg, #22d3ee, #06b6d4);
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(8, 145, 178, 0.35);
}

.login-footer {
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
  margin-top: 24px;
}

.login-footer a {
  color: #0891b2;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
  transition: color 0.2s;
}

.login-footer a:hover {
  color: #06b6d4;
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #ccfbf1 inset;
  padding: 4px 12px;
  transition: box-shadow 0.2s;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #06b6d4 inset;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

@media (max-width: 900px) {
  .login-left {
    display: none;
  }
  .login-right {
    width: 100%;
    min-width: unset;
  }
}
</style>
