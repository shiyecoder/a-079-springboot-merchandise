<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧：头像卡片 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="avatar-section">
            <div class="avatar-wrapper" @click="avatarInput?.click()">
              <el-avatar :size="100" :src="form.avatar" icon="UserFilled" />
              <div class="avatar-overlay"><el-icon size="20"><Camera /></el-icon><span>更换头像</span></div>
            </div>
            <input ref="avatarInput" type="file" accept="image/*" style="display:none" @change="handleAvatarUpload" />
            <h3 class="user-name">{{ form.nickname || form.username }}</h3>
            <p class="user-role">
              <el-tag type="danger">管理员</el-tag>
            </p>
            <div class="user-meta">
              <div class="meta-item">
                <el-icon><User /></el-icon>
                <span>{{ form.username }}</span>
              </div>
              <div class="meta-item" v-if="form.phone">
                <el-icon><Phone /></el-icon>
                <span>{{ form.phone }}</span>
              </div>
              <div class="meta-item" v-if="form.email">
                <el-icon><Message /></el-icon>
                <span>{{ form.email }}</span>
              </div>
              <div class="meta-item" v-if="form.createTime">
                <el-icon><Calendar /></el-icon>
                <span>{{ $formatTime(form.createTime) }} 注册</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：信息修改 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form :model="form" label-width="80px" style="max-width: 480px; margin-top: 16px;" v-loading="loading">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" disabled />
                </el-form-item>
                <el-form-item label="昵称">
                  <el-input v-model="form.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="form.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="form.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSave">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px" style="max-width: 480px; margin-top: 16px;">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                </el-form-item>
                <el-form-item>
                  <el-button type="warning" @click="handleChangePwd">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, inject, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera, User, Phone, Message, Calendar } from '@element-plus/icons-vue'
import { getUserInfo, updateInfo, updatePassword, uploadFile } from '../../api'

const refreshUserInfo = inject('refreshUserInfo', null)

const loading = ref(false)
const activeTab = ref('info')
const form = ref({ username: '', nickname: '', phone: '', email: '', avatar: '', createTime: '' })
const avatarInput = ref(null)

const pwdRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    form.value = res.data
  } catch (e) {}
  loading.value = false
})

async function handleAvatarUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadFile(file)
    form.value.avatar = res.data
    await updateInfo({ avatar: form.value.avatar })
    ElMessage.success('头像更新成功')
    refreshUserInfo?.()
  } catch (err) {
    ElMessage.error('上传失败')
  }
  e.target.value = ''
}

async function handleSave() {
  try {
    await updateInfo({
      nickname: form.value.nickname,
      phone: form.value.phone,
      email: form.value.email,
      avatar: form.value.avatar
    })
    ElMessage.success('修改成功')
    refreshUserInfo?.()
  } catch (e) {}
}

async function handleChangePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await updatePassword({ oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.removeItem('token')
    localStorage.removeItem('userType')
    location.href = '/login'
  } catch (e) {}
}
</script>

<style scoped>
.profile-page {
  max-width: 960px;
}
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0 10px;
}
.avatar-wrapper {
  position: relative;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
}
.avatar-wrapper:hover .avatar-overlay { opacity: 1; }
.avatar-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.25s;
  border-radius: 50%;
}
.user-name {
  margin: 14px 0 6px;
  font-size: 18px;
  color: #333;
}
.user-role {
  margin: 0 0 16px;
}
.user-meta {
  width: 100%;
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #666;
  padding: 0 12px;
}
.meta-item .el-icon {
  color: #999;
}
</style>
