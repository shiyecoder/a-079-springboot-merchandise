<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title"><span class="dot"></span>收货地址</div>
      <el-button type="primary" icon="Plus" class="add-btn" @click="handleAdd">新增地址</el-button>
    </div>
    <el-table :data="addressList" v-loading="loading" class="dp-table">
      <el-table-column prop="receiver" label="收货人" />
      <el-table-column prop="phone" label="联系电话" />
      <el-table-column label="详细地址" show-overflow-tooltip>
        <template #default="{ row }">{{ row.province }}{{ row.city }}{{ row.area }}{{ row.detailAddress }}</template>
      </el-table-column>
      <el-table-column label="默认" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault === 1" class="default-tag" round>默认地址</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="primary" class="action-btn edit-btn" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" class="action-btn del-btn" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地址' : '新增地址'" width="500px" class="dp-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" class="dp-form">
        <el-form-item label="收货人" prop="receiver">
          <el-input v-model="form.receiver" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-input v-model="form.province" placeholder="如：广东省" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="form.city" placeholder="如：深圳市" />
        </el-form-item>
        <el-form-item label="区县" prop="area">
          <el-input v-model="form.area" placeholder="如：南山区" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" class="dopamine-switch" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" class="dialog-cancel">取消</el-button>
        <el-button type="primary" class="dialog-submit" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress } from '../../api'

const addressList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({ receiver: '', phone: '', province: '', city: '', area: '', detailAddress: '', isDefault: 0 })
const rules = {
  receiver: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  area: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getAddressList()
    addressList.value = res.data || []
  } catch (e) {}
  loading.value = false
}

function handleAdd() {
  isEdit.value = false
  form.value = { receiver: '', phone: '', province: '', city: '', area: '', detailAddress: '', isDefault: 0 }
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateAddress(form.value)
  } else {
    await addAddress(form.value)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该地址？', '提示')
  await deleteAddress(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-card {
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 800;
  color: #2F3542;
}
.page-title .dot {
  width: 8px;
  height: 24px;
  background: linear-gradient(180deg, #FF9A44, #FC6076);
  border-radius: 4px;
}
.add-btn {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important;
  border-radius: 12px !important;
  font-weight: 800;
  padding: 0 24px;
  height: 40px;
}
.add-btn:hover { box-shadow: 0 6px 16px rgba(79, 172, 254, 0.4); transform: translateY(-2px); }

:deep(.dp-table .el-table__header th) {
  background: #FFF0F3 !important;
  color: #FC6076;
  font-weight: 800;
  font-size: 14px;
}
:deep(.dp-table .el-table__row:hover > td) {
  background: #FFF9F2 !important;
}

.default-tag {
  background: linear-gradient(135deg, #38EF7D, #11998E) !important;
  color: #fff !important;
  border: none !important;
  font-weight: bold;
}

.action-btn { font-weight: 800; }
.edit-btn { color: #4FACFE !important; }
.edit-btn:hover { color: #00F2FE !important; }
.del-btn { color: #FF4757 !important; }
.del-btn:hover { color: #FC6076 !important; }

:deep(.dp-form .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 2px #FFE0E6 inset;
}
:deep(.dp-form .el-input__wrapper:hover),
:deep(.dp-form .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #FC6076 inset;
}
:deep(.dp-form .el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 0 0 2px #FFE0E6 inset;
  padding: 12px;
}
:deep(.dp-form .el-textarea__inner:hover),
:deep(.dp-form .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #FC6076 inset;
}
:deep(.dopamine-switch.is-checked .el-switch__core) {
  background-color: #38EF7D;
  border-color: #38EF7D;
}

.dialog-cancel { border-radius: 12px; font-weight: 700; border: 2px solid #FFE0E6; }
.dialog-submit {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important;
  border-radius: 12px;
  font-weight: 800;
}
:deep(.dp-dialog .el-dialog) { border-radius: 20px; }
</style>
