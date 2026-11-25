<template>
  <div class="register-container">
    <div class="register-left">
      <img src="/login-bg.png" alt="周边交易" class="register-cover" />
      <div class="register-left-overlay">
        <h1>开启你的周边之旅</h1>
        <p>注册成为会员，发现并交易心仪的周边好物</p>
      </div>
    </div>
    <div class="register-right">
      <div class="register-card">
        <div class="register-brand">
          <span class="brand-icon">🛍</span>
          <span class="brand-text">周边交易</span>
        </div>
        <h2 class="register-title">创建账号</h2>
        <p class="register-subtitle">填写以下信息完成注册</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码"
                      prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码"
                      prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="昵称" prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="userType">
            <el-select v-model="form.userType" placeholder="选择角色" style="width: 100%">
              <el-option label="普通用户" :value="2" />
              <el-option label="商家" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="register-btn" @click="handleRegister">
              注 册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">去登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  userType: 2
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' },
             { min: 3, max: 20, message: '长度3-20个字符', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' },
             { min: 6, max: 20, message: '长度6-20个字符', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' },
                    { validator: validateConfirm, trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  background: #f0fdfa;
}

.register-left {
  flex: 1;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: stretch;
}

.register-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.register-left-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 48px 40px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.55) 0%, transparent 100%);
  color: #fff;
}

.register-left-overlay h1 {
  font-size: 30px;
  font-weight: 700;
  margin: 0 0 10px 0;
  letter-spacing: 1px;
}

.register-left-overlay p {
  font-size: 15px;
  opacity: 0.9;
  margin: 0;
  font-weight: 300;
}

.register-right {
  width: 500px;
  min-width: 440px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  box-shadow: -4px 0 24px rgba(0, 0, 0, 0.04);
  overflow-y: auto;
}

.register-card {
  width: 100%;
  max-width: 380px;
}

.register-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 28px;
}

.brand-icon {
  font-size: 28px;
}

.brand-text {
  font-size: 20px;
  font-weight: 700;
  color: #0891b2;
}

.register-title {
  font-size: 26px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 8px 0;
}

.register-subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 28px 0;
}

.register-btn {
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

.register-btn:hover {
  background: linear-gradient(135deg, #22d3ee, #06b6d4);
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(8, 145, 178, 0.35);
}

.register-footer {
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
  margin-top: 20px;
}

.register-footer a {
  color: #0891b2;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
  transition: color 0.2s;
}

.register-footer a:hover {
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

:deep(.el-select .el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #ccfbf1 inset;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

@media (max-width: 900px) {
  .register-left {
    display: none;
  }
  .register-right {
    width: 100%;
    min-width: unset;
  }
}
</style>
