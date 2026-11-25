<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>商品管理</h3>
      <div class="search-bar">
        <el-input v-model="searchName" placeholder="搜索商品名称" style="width: 200px" clearable @clear="loadData" @keyup.enter="loadData" />
        <el-select v-model="searchAudit" placeholder="审核状态" clearable style="width: 120px" @change="loadData">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
        <el-select v-model="searchShelf" placeholder="上架状态" clearable style="width: 120px" @change="loadData">
          <el-option label="已上架" :value="1" />
          <el-option label="已下架" :value="0" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="商品图片" width="80">
        <template #default="{ row }">
          <el-image :src="row.image" fit="cover" style="width:50px;height:50px;border-radius:4px" :preview-src-list="[row.image]" />
        </template>
      </el-table-column>
      <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" />
      <el-table-column prop="shopName" label="所属商家" show-overflow-tooltip />
      <el-table-column label="价格">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="70" />
      <el-table-column prop="sales" label="销量" width="70" />
      <el-table-column label="审核" width="70">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 0" type="warning">待审</el-tag>
          <el-tag v-else-if="row.auditStatus === 1" type="success">通过</el-tag>
          <el-tag v-else type="danger">拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="上架" width="70">
        <template #default="{ row }">
          <el-tag :type="row.shelfStatus === 1 ? 'success' : 'info'">{{ row.shelfStatus === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button size="small" link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button size="small" link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.auditStatus === 0" size="small" link type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-if="row.auditStatus === 0" size="small" link type="danger" @click="handleAudit(row, 2)">拒绝</el-button>
          <el-button v-if="row.auditStatus === 1 && row.shelfStatus === 1" size="small" link type="warning" @click="handleShelf(row, 0)">下架</el-button>
          <el-button v-if="row.auditStatus === 1 && row.shelfStatus === 0" size="small" link type="success" @click="handleShelf(row, 1)">上架</el-button>
          <el-button size="small" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="商品详情" width="600px">
      <el-descriptions :column="2" border v-if="currentGoods">
        <el-descriptions-item label="商品名称">{{ currentGoods.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ currentGoods.categoryName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ currentGoods.price }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ currentGoods.stock }}</el-descriptions-item>
        <el-descriptions-item label="销量">{{ currentGoods.sales }}</el-descriptions-item>
        <el-descriptions-item label="所属商家">{{ currentGoods.shopName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag v-if="currentGoods.auditStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="currentGoods.auditStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="上架状态">
          <el-tag :type="currentGoods.shelfStatus === 1 ? 'success' : 'info'">{{ currentGoods.shelfStatus === 1 ? '上架' : '下架' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品介绍" :span="2">{{ currentGoods.intro || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ currentGoods.auditRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ $formatTime(currentGoods.publishTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ $formatTime(currentGoods.auditTime) }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="currentGoods && currentGoods.image" style="margin-top: 12px;">
        <p style="font-weight: 600; margin-bottom: 8px;">商品图片：</p>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
          <el-image v-for="(img, idx) in allImages" :key="idx" :src="img" fit="cover"
            style="width:100px;height:100px;border-radius:6px" :preview-src-list="allImages" :initial-index="idx" />
        </div>
      </div>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑商品" width="520px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="商品图片">
          <div class="img-uploader" @click="triggerUpload('goodsImageInput')">
            <el-image v-if="editForm.image" :src="editForm.image" fit="cover" class="img-preview" />
            <div v-else class="img-placeholder"><el-icon size="24"><Plus /></el-icon><span>上传主图</span></div>
            <div class="img-mask"><el-icon size="16"><Upload /></el-icon> 更换</div>
          </div>
          <input ref="goodsImageInput" type="file" accept="image/*" style="display:none" @change="handleImageUpload" />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="editForm.goodsName" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="editForm.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="editForm.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品介绍">
          <el-input v-model="editForm.intro" type="textarea" :rows="3" />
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'
import { getGoodsManageList, getGoodsDetail, updateGoods, auditGoods, shelfGoods, deleteGoods, uploadFile } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchName = ref('')
const searchAudit = ref(null)
const searchShelf = ref(null)

const detailVisible = ref(false)
const currentGoods = ref(null)

const editVisible = ref(false)
const editForm = ref({})
const editId = ref(null)
const goodsImageInput = ref(null)

const allImages = computed(() => {
  if (!currentGoods.value) return []
  const imgs = [currentGoods.value.image]
  if (currentGoods.value.images) {
    imgs.push(...currentGoods.value.images.split(',').filter(Boolean))
  }
  return imgs
})

onMounted(() => loadData())

function triggerUpload(refName) {
  if (refName === 'goodsImageInput') goodsImageInput.value?.click()
}

async function handleImageUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadFile(file)
    editForm.value.image = res.data
    ElMessage.success('图片上传成功')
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
    if (searchAudit.value !== null && searchAudit.value !== '') params.auditStatus = searchAudit.value
    if (searchShelf.value !== null && searchShelf.value !== '') params.shelfStatus = searchShelf.value
    const res = await getGoodsManageList(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleDetail(row) {
  try {
    const res = await getGoodsDetail(row.id)
    currentGoods.value = res.data
    detailVisible.value = true
  } catch (e) {}
}

function handleEdit(row) {
  editId.value = row.id
  editForm.value = {
    goodsName: row.goodsName,
    price: Number(row.price),
    stock: row.stock,
    intro: row.intro,
    image: row.image
  }
  editVisible.value = true
}

async function submitEdit() {
  try {
    await updateGoods({ id: editId.value, ...editForm.value })
    ElMessage.success('更新成功')
    editVisible.value = false
    loadData()
  } catch (e) {}
}

async function handleAudit(row, status) {
  const action = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定${action}该商品审核？`, '提示')
  await auditGoods(row.id, { auditStatus: status })
  ElMessage.success('操作成功')
  loadData()
}

async function handleShelf(row, status) {
  const action = status === 1 ? '上架' : '下架'
  await ElMessageBox.confirm(`确定${action}该商品？`, '提示')
  await shelfGoods(row.id, { shelfStatus: status })
  ElMessage.success('操作成功')
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该商品？删除后不可恢复！', '警告', { type: 'warning' })
  await deleteGoods(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.search-bar { display: flex; gap: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.img-uploader {
  position: relative; width: 100px; height: 100px; border-radius: 8px; overflow: hidden;
  cursor: pointer; border: 1px dashed #dcdfe6;
}
.img-uploader:hover { border-color: #409eff; }
.img-uploader:hover .img-mask { opacity: 1; }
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
