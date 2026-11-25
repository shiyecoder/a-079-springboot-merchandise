<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>用户管理</h3>
      <div class="search-bar">
        <el-input v-model="searchName" placeholder="搜索用户名/昵称/手机号" style="width: 240px" clearable @clear="loadData" @keyup.enter="loadData" />
        <el-select v-model="searchType" placeholder="用户类型" clearable style="width: 120px" @change="loadData">
          <el-option label="管理员" :value="1" />
          <el-option label="普通用户" :value="2" />
          <el-option label="商家" :value="3" />
        </el-select>
        <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 100px" @change="loadData">
          <el-option label="正常" :value="0" />
          <el-option label="禁用" :value="1" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column label="头像" width="70">
        <template #default="{ row }">
          <el-avatar :size="36" :src="row.avatar" icon="UserFilled" />
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
      <el-table-column label="角色" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.userType === 1" type="danger">管理员</el-tag>
          <el-tag v-else-if="row.userType === 3" type="warning">商家</el-tag>
          <el-tag v-else>用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="70">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" show-overflow-tooltip>
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button v-if="row.userType !== 1" size="small" link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.userType !== 1" size="small" link :type="row.status === 0 ? 'danger' : 'success'"
                     @click="handleStatus(row)">{{ row.status === 0 ? '禁用' : '启用' }}</el-button>
          <el-button v-if="row.userType !== 1" size="small" link type="warning" @click="handleReset(row)">重置密码</el-button>
          <el-button v-if="row.userType !== 1" size="small" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="500px">
      <el-descriptions :column="2" border v-if="currentUser">
        <el-descriptions-item label="头像" :span="2">
          <el-avatar :size="60" :src="currentUser.avatar" icon="UserFilled" />
        </el-descriptions-item>
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ currentUser.nickname }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentUser.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag v-if="currentUser.userType === 1" type="danger">管理员</el-tag>
          <el-tag v-else-if="currentUser.userType === 3" type="warning">商家</el-tag>
          <el-tag v-else>普通用户</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 0 ? 'success' : 'danger'">{{ currentUser.status === 0 ? '正常' : '禁用' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">{{ $formatTime(currentUser.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑用户" width="480px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="头像">
          <div class="avatar-uploader" @click="triggerUpload('avatarInput')">
            <el-avatar v-if="editForm.avatar" :size="64" :src="editForm.avatar" />
            <div v-else class="avatar-placeholder"><el-icon size="24"><Plus /></el-icon></div>
            <div class="avatar-mask"><el-icon size="16"><Upload /></el-icon> 更换</div>
          </div>
          <input ref="avatarInput" type="file" accept="image/*" style="display:none" @change="handleAvatarUpload" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.userType" style="width: 100%">
            <el-option label="普通用户" :value="2" />
            <el-option label="商家" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'
import { getUserList, getUserDetail, updateUser, deleteUser, updateUserStatus, resetPassword, uploadFile } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchName = ref('')
const searchType = ref(null)
const searchStatus = ref(null)

const detailVisible = ref(false)
const currentUser = ref(null)

const editVisible = ref(false)
const editForm = ref({})
const editId = ref(null)
const avatarInput = ref(null)

onMounted(() => loadData())

function triggerUpload(refName) {
  if (refName === 'avatarInput') avatarInput.value?.click()
}

async function handleAvatarUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadFile(file)
    editForm.value.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch (err) {
    ElMessage.error('上传失败')
  }
  e.target.value = ''
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchName.value) params.keyword = searchName.value
    if (searchType.value !== null && searchType.value !== '') params.userType = searchType.value
    if (searchStatus.value !== null && searchStatus.value !== '') params.status = searchStatus.value
    const res = await getUserList(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleDetail(row) {
  try {
    const res = await getUserDetail(row.id)
    currentUser.value = res.data
    detailVisible.value = true
  } catch (e) {}
}

function handleEdit(row) {
  editId.value = row.id
  editForm.value = { nickname: row.nickname, phone: row.phone, email: row.email, avatar: row.avatar, userType: row.userType }
  editVisible.value = true
}

async function submitEdit() {
  try {
    await updateUser(editId.value, editForm.value)
    ElMessage.success('更新成功')
    editVisible.value = false
    loadData()
  } catch (e) {}
}

async function handleStatus(row) {
  const newStatus = row.status === 0 ? 1 : 0
  await ElMessageBox.confirm(`确定${newStatus === 1 ? '禁用' : '启用'}该用户？`, '提示')
  await updateUserStatus(row.id, newStatus)
  ElMessage.success('操作成功')
  loadData()
}

async function handleReset(row) {
  await ElMessageBox.confirm('确定重置该用户密码为123456？', '提示')
  await resetPassword(row.id)
  ElMessage.success('密码已重置为123456')
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该用户？删除后不可恢复！', '警告', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.search-bar { display: flex; gap: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.avatar-uploader {
  position: relative; width: 64px; height: 64px; border-radius: 50%; overflow: hidden;
  cursor: pointer; border: 1px dashed #dcdfe6; display: flex; align-items: center; justify-content: center;
}
.avatar-uploader:hover { border-color: #409eff; }
.avatar-uploader:hover .avatar-mask { opacity: 1; }
.avatar-placeholder { color: #8c939d; }
.avatar-mask {
  position: absolute; inset: 0; background: rgba(0,0,0,0.5); color: #fff;
  display: flex; align-items: center; justify-content: center; gap: 2px;
  font-size: 12px; opacity: 0; transition: opacity 0.2s;
}
</style>
