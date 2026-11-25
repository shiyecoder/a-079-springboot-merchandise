<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>商家管理</h3>
      <div class="search-bar">
        <el-input v-model="searchName" placeholder="搜索店铺名/联系人" style="width: 220px" clearable @clear="loadData" @keyup.enter="loadData" />
        <el-select v-model="searchStatus" placeholder="审核状态" clearable style="width: 120px" @change="loadData">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
          <el-option label="已禁用" :value="3" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="shopName" label="店铺名称" show-overflow-tooltip />
      <el-table-column prop="contactPerson" label="联系人" />
      <el-table-column prop="contactPhone" label="联系电话" />
      <el-table-column label="营业执照" width="80">
        <template #default="{ row }">
          <el-image v-if="row.businessLicense" :src="row.businessLicense" fit="cover" style="width:50px;height:50px" :preview-src-list="[row.businessLicense]" />
          <span v-else>无</span>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.shopStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.shopStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="row.shopStatus === 2" type="danger">已驳回</el-tag>
          <el-tag v-else type="info">已禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="入驻时间" show-overflow-tooltip>
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button size="small" link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button size="small" link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.shopStatus === 0" size="small" link type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-if="row.shopStatus === 0" size="small" link type="danger" @click="handleAudit(row, 2)">拒绝</el-button>
          <el-button v-if="row.shopStatus === 1" size="small" link type="danger" @click="handleStatusChange(row, 3)">禁用</el-button>
          <el-button v-if="row.shopStatus === 3" size="small" link type="success" @click="handleStatusChange(row, 1)">启用</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="商家详情" width="550px">
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="店铺名称">{{ currentRow.shopName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentRow.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentRow.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="店铺状态">
          <el-tag v-if="currentRow.shopStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="currentRow.shopStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="currentRow.shopStatus === 2" type="danger">已驳回</el-tag>
          <el-tag v-else type="info">已禁用</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="店铺简介" :span="2">{{ currentRow.shopIntro || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ currentRow.auditRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入驻时间">{{ $formatTime(currentRow.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ $formatTime(currentRow.auditTime) }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="currentRow && currentRow.businessLicense" style="margin-top: 12px;">
        <p style="font-weight: 600; margin-bottom: 8px;">营业执照：</p>
        <el-image :src="currentRow.businessLicense" fit="contain" style="max-width: 100%; max-height: 300px;" :preview-src-list="[currentRow.businessLicense]" />
      </div>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑商家" width="500px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="店铺头像">
          <div class="img-uploader" @click="triggerUpload('shopAvatarInput')">
            <el-image v-if="editForm.shopAvatar" :src="editForm.shopAvatar" fit="cover" class="img-preview" />
            <div v-else class="img-placeholder"><el-icon size="24"><Plus /></el-icon><span>上传头像</span></div>
            <div class="img-mask"><el-icon size="16"><Upload /></el-icon> 更换</div>
          </div>
          <input ref="shopAvatarInput" type="file" accept="image/*" style="display:none" @change="e => handleUpload(e, 'shopAvatar')" />
        </el-form-item>
        <el-form-item label="营业执照">
          <div class="img-uploader img-uploader-rect" @click="triggerUpload('licenseInput')">
            <el-image v-if="editForm.businessLicense" :src="editForm.businessLicense" fit="cover" class="img-preview" />
            <div v-else class="img-placeholder"><el-icon size="24"><Plus /></el-icon><span>上传执照</span></div>
            <div class="img-mask"><el-icon size="16"><Upload /></el-icon> 更换</div>
          </div>
          <input ref="licenseInput" type="file" accept="image/*" style="display:none" @change="e => handleUpload(e, 'businessLicense')" />
        </el-form-item>
        <el-form-item label="店铺名称">
          <el-input v-model="editForm.shopName" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="editForm.contactPerson" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.contactPhone" />
        </el-form-item>
        <el-form-item label="店铺简介">
          <el-input v-model="editForm.shopIntro" type="textarea" :rows="3" />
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
import { getMerchantList, getMerchantDetail, auditMerchant, adminUpdateMerchant, updateMerchantStatus, uploadFile } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchName = ref('')
const searchStatus = ref(null)

const detailVisible = ref(false)
const currentRow = ref(null)

const editVisible = ref(false)
const editForm = ref({})
const editId = ref(null)
const shopAvatarInput = ref(null)
const licenseInput = ref(null)

onMounted(() => loadData())

function triggerUpload(refName) {
  const refs = { shopAvatarInput, licenseInput }
  refs[refName]?.value?.click()
}

async function handleUpload(e, field) {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadFile(file)
    editForm.value[field] = res.data
    ElMessage.success('上传成功')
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
    if (searchStatus.value !== null && searchStatus.value !== '') params.shopStatus = searchStatus.value
    const res = await getMerchantList(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleDetail(row) {
  try {
    const res = await getMerchantDetail(row.id)
    currentRow.value = res.data
    detailVisible.value = true
  } catch (e) {}
}

function handleEdit(row) {
  editId.value = row.id
  editForm.value = {
    shopName: row.shopName,
    shopAvatar: row.shopAvatar,
    businessLicense: row.businessLicense,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    shopIntro: row.shopIntro
  }
  editVisible.value = true
}

async function submitEdit() {
  try {
    await adminUpdateMerchant(editId.value, editForm.value)
    ElMessage.success('更新成功')
    editVisible.value = false
    loadData()
  } catch (e) {}
}

async function handleAudit(row, status) {
  const action = status === 1 ? '通过' : '拒绝'
  const { value } = await ElMessageBox.prompt('请输入审核备注（可选）', `${action}审核`, {
    confirmButtonText: '确定', cancelButtonText: '取消', inputValue: ''
  })
  await auditMerchant(row.id, { shopStatus: status, auditRemark: value || '' })
  ElMessage.success('操作成功')
  loadData()
}

async function handleStatusChange(row, status) {
  const action = status === 3 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}该商家？`, '提示')
  await updateMerchantStatus(row.id, status)
  ElMessage.success('操作成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.search-bar { display: flex; gap: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.img-uploader {
  position: relative; width: 80px; height: 80px; border-radius: 8px; overflow: hidden;
  cursor: pointer; border: 1px dashed #dcdfe6;
}
.img-uploader:hover { border-color: #409eff; }
.img-uploader:hover .img-mask { opacity: 1; }
.img-uploader-rect { width: 120px; height: 80px; }
.img-preview { width: 100%; height: 100%; }
.img-placeholder {
  width: 100%; height: 100%; display: flex; flex-direction: column;
  align-items: center; justify-content: center; color: #8c939d; gap: 4px; font-size: 12px;
}
.img-mask {
  position: absolute; inset: 0; background: rgba(0,0,0,0.5); color: #fff;
  display: flex; align-items: center; justify-content: center; gap: 3px;
  font-size: 12px; opacity: 0; transition: opacity 0.2s;
}
</style>
