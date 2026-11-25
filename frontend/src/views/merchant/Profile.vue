<template>
  <el-card shadow="hover">
    <h3 style="margin:0 0 20px 0">店铺信息</h3>
    <el-form ref="formRef" :model="form" label-width="90px" style="max-width: 550px" v-loading="loading">
      <el-form-item label="店铺头像">
        <el-upload class="avatar-uploader" :show-file-list="false" action="/api/upload/image"
                   :headers="uploadHeaders" :on-success="handleLogoSuccess">
          <el-image v-if="form.shopAvatar" :src="form.shopAvatar" fit="cover" style="width:100px;height:100px;border-radius:8px" />
          <el-icon v-else class="uploader-icon" size="28"><Plus /></el-icon>
        </el-upload>
      </el-form-item>
      <el-form-item label="店铺名称">
        <el-input v-model="form.shopName" />
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="form.contactPerson" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.contactPhone" />
      </el-form-item>
      <el-form-item label="店铺简介">
        <el-input v-model="form.shopIntro" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="营业执照">
        <el-upload class="license-uploader" :show-file-list="false" action="/api/upload/image"
                   :headers="uploadHeaders" :on-success="handleLicenseSuccess">
          <el-image v-if="form.businessLicense" :src="form.businessLicense" fit="cover" style="width:200px;height:140px;border-radius:4px" />
          <div v-else class="license-placeholder">
            <el-icon size="28"><Plus /></el-icon>
            <span>上传营业执照</span>
          </div>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSave">保存修改</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantInfo, updateMerchant, getUserInfo } from '../../api'

const loading = ref(false)
const formRef = ref(null)
const form = ref({ shopName: '', contactPerson: '', contactPhone: '', shopIntro: '', shopAvatar: '', businessLicense: '' })

const uploadHeaders = computed(() => ({ token: localStorage.getItem('token') }))

onMounted(async () => {
  loading.value = true
  try {
    const res = await getMerchantInfo()
    if (res.data) form.value = res.data
  } catch (e) {}
  loading.value = false
})

function handleLogoSuccess(res) {
  if (res.code === 200) form.value.shopAvatar = res.data
}

function handleLicenseSuccess(res) {
  if (res.code === 200) form.value.businessLicense = res.data
}

async function handleSave() {
  await updateMerchant(form.value)
  ElMessage.success('保存成功')
}
</script>

<style scoped>
.avatar-uploader { border: 1px dashed #d9d9d9; border-radius: 8px; display: inline-block; width: 102px; height: 102px; cursor: pointer; }
.uploader-icon { display: flex; align-items: center; justify-content: center; width: 100px; height: 100px; color: #999; }
.license-uploader { border: 1px dashed #d9d9d9; border-radius: 4px; display: inline-block; cursor: pointer; }
.license-placeholder { width: 200px; height: 140px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; gap: 8px; }
</style>
