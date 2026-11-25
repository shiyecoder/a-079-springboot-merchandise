<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>分类管理</h3>
      <el-button type="primary" icon="Plus" @click="handleAdd">添加分类</el-button>
    </div>
    <el-table :data="pagedData" row-key="id" stripe v-loading="loading" default-expand-all>
      <el-table-column prop="categoryName" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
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
        :page-sizes="[10, 20, 50]" :total="tableData.length"
        layout="total, sizes, prev, pager, next, jumper" />
    </div>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '添加分类'" width="450px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类">
          <el-select v-model="form.parentId" placeholder="无（一级分类）" clearable style="width: 100%">
            <el-option v-for="cat in topCategories" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getCategoryTree, addCategory, updateCategory, deleteCategory } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const pagedData = computed(() => {
  const start = (page.value - 1) * size.value
  return tableData.value.slice(start, start + size.value)
})
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({ categoryName: '', parentId: null, sortOrder: 0 })
const rules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

// 获取所有一级分类（parentId为0或null）
const topCategories = computed(() => {
  const flatList = []
  const flatten = (list) => {
    list.forEach(item => {
      if (!item.parentId || item.parentId === 0) flatList.push(item)
    })
  }
  flatten(tableData.value)
  return flatList
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    tableData.value = res.data
  } catch (e) {}
  loading.value = false
}

function handleAdd() {
  isEdit.value = false
  form.value = { categoryName: '', parentId: null, sortOrder: 0 }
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
    await updateCategory(form.value)
  } else {
    await addCategory(form.value)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该分类？', '提示')
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
