<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>商品管理</h3>
      <el-button type="primary" icon="Plus" @click="handleAdd">发布商品</el-button>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column label="商品图片">
        <template #default="{ row }">
          <el-image :src="row.image" fit="cover" style="width:50px;height:50px;border-radius:4px" />
        </template>
      </el-table-column>
      <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip />
      <el-table-column label="价格"><template #default="{ row }">¥{{ row.price }}</template></el-table-column>
      <el-table-column prop="stock" label="库存" />
      <el-table-column prop="sales" label="销量" />
      <el-table-column label="审核状态">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="上架状态">
        <template #default="{ row }">
          <el-switch v-if="row.auditStatus === 1" :model-value="row.shelfStatus === 1" @change="handleShelf(row)" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="130">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 发布/编辑商品 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '发布商品'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :min="0.01" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="封面图" prop="image">
          <el-upload class="cover-uploader" :show-file-list="false" action="/api/upload/image"
                     :headers="uploadHeaders" :on-success="handleCoverSuccess">
            <el-image v-if="form.image" :src="form.image" fit="cover" style="width:120px;height:120px;border-radius:4px" />
            <el-icon v-else class="uploader-icon" size="32"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.intro" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGoodsManageList, publishGoods, updateGoods, shelfGoods, deleteGoods, getCategoryTree } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const categories = ref([])
const form = ref({ goodsName: '', categoryId: null, price: 0, stock: 0, image: '', intro: '' })
const rules = {
  goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const uploadHeaders = computed(() => ({ token: localStorage.getItem('token') }))

onMounted(async () => {
  try {
    const res = await getCategoryTree()
    const flat = []
    const flatten = (list) => list.forEach(item => { flat.push(item); if (item.children) flatten(item.children) })
    flatten(res.data || [])
    categories.value = flat
  } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await getGoodsManageList({ page: page.value, size: size.value })
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

function handleAdd() {
  isEdit.value = false
  form.value = { goodsName: '', categoryId: null, price: 0, stock: 0, image: '', intro: '' }
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

function handleCoverSuccess(res) {
  if (res.code === 200) form.value.image = res.data
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateGoods(form.value)
  } else {
    await publishGoods(form.value)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

async function handleShelf(row) {
  const newShelf = row.shelfStatus === 1 ? 0 : 1
  await shelfGoods(row.id, { shelfStatus: newShelf })
  ElMessage.success(newShelf === 1 ? '已上架' : '已下架')
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该商品？', '提示')
  await deleteGoods(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.cover-uploader { border: 1px dashed #d9d9d9; border-radius: 6px; display: inline-block; width: 122px; height: 122px; }
.uploader-icon { display: flex; align-items: center; justify-content: center; width: 120px; height: 120px; color: #999; }
</style>
