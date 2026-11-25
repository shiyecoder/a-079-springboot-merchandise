<template>
  <div class="profile-page">
    <div class="profile-left">
      <div class="avatar-section">
        <el-upload class="avatar-uploader" :show-file-list="false"
                   action="/api/upload/image" :headers="uploadHeaders"
                   :on-success="handleAvatarSuccess">
          <div class="avatar-wrap">
            <el-avatar :size="110" :src="form.avatar || ''" icon="UserFilled" />
            <div class="avatar-mask"><el-icon size="24"><Camera /></el-icon>更换头像</div>
          </div>
        </el-upload>
        <h3 class="user-nick">{{ form.nickname || '用户' }}</h3>
        <p class="user-name">@{{ form.username }}</p>
      </div>
    </div>
    <div class="profile-right">
      <div class="section-card" v-loading="loading">
        <div class="section-title"><span class="dot"></span>基本信息</div>
        <el-form ref="formRef" :model="form" label-width="80px" class="dp-form">
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="save-btn" @click="handleSave">保存修改 🌟</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="section-card">
        <div class="section-title"><span class="dot"></span>修改密码</div>
        <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="80px" class="dp-form">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button class="pwd-btn" @click="handleChangePwd">修改密码 🔐</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { getUserInfo, updateInfo, updatePassword } from '../../api'

const loading = ref(false)
const formRef = ref(null)
const form = ref({ username: '', nickname: '', phone: '', email: '', avatar: '' })
const pwdRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }]
}

const uploadHeaders = computed(() => ({ token: localStorage.getItem('token') }))

onMounted(async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    form.value = res.data
  } catch (e) {}
  loading.value = false
})

function handleAvatarSuccess(res) {
  if (res.code === 200) {
    form.value.avatar = res.data
    ElMessage.success('头像上传成功')
  }
}

async function handleSave() {
  await updateInfo(form.value)
  ElMessage.success('修改成功')
}

async function handleChangePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await updatePassword(pwdForm.value)
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.removeItem('token')
    location.href = '/login'
  } catch (e) {}
}
</script>

<style scoped>
.profile-page {
  display: flex;
  gap: 32px;
}
.profile-left {
  width: 300px;
  flex-shrink: 0;
}
.avatar-section {
  background: #fff;
  border-radius: 24px;
  padding: 40px 24px;
  text-align: center;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}
.avatar-wrap {
  position: relative;
  display: inline-block;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.15);
}
.avatar-wrap .el-avatar {
  border: 4px solid #FFE0E6;
}
.avatar-mask {
  position: absolute;
  inset: 0;
  background: rgba(252, 96, 118, 0.7);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 13px;
  font-weight: bold;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 50%;
}
.avatar-wrap:hover .avatar-mask { opacity: 1; }
.user-nick { font-size: 22px; color: #2F3542; margin: 20px 0 6px; font-weight: 800; }
.user-name { font-size: 14px; color: #A4B0BE; margin: 0; font-weight: 600; }

.profile-right { flex: 1; display: flex; flex-direction: column; gap: 24px; }

.section-card {
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}
.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 800;
  color: #2F3542;
  margin-bottom: 28px;
}
.section-title .dot {
  width: 8px;
  height: 24px;
  background: linear-gradient(180deg, #FF9A44, #FC6076);
  border-radius: 4px;
}

.dp-form { max-width: 480px; }
:deep(.dp-form .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 2px #FFE0E6 inset;
  padding: 6px 12px;
  transition: all 0.3s;
}
:deep(.dp-form .el-input__wrapper:hover),
:deep(.dp-form .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #FC6076 inset;
  transform: translateY(-1px);
}

.save-btn {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important;
  color: #fff !important;
  border-radius: 12px !important;
  font-weight: 800;
  padding: 0 32px !important;
  height: 44px;
  font-size: 15px;
}
.save-btn:hover { box-shadow: 0 6px 20px rgba(79, 172, 254, 0.4); transform: translateY(-2px); }

.pwd-btn {
  background: linear-gradient(135deg, #F6D365, #FDA085) !important;
  border: none !important;
  color: #fff !important;
  border-radius: 12px !important;
  font-weight: 800;
  padding: 0 32px !important;
  height: 44px;
  font-size: 15px;
}
.pwd-btn:hover { box-shadow: 0 6px 20px rgba(253, 160, 133, 0.4); transform: translateY(-2px); }
</style>
